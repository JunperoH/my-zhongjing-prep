"use client";

import { FormEvent, useEffect, useMemo, useState } from "react";

type SubjectKey = "basis" | "building";

type StudyTask = {
  id: string;
  subject: SubjectKey;
  title: string;
  detail: string;
  minutes: number;
};

type StudyLog = {
  id: string;
  date: string;
  subject: SubjectKey;
  minutes: number;
  questions: number;
  accuracy: number;
};

type WeakNote = {
  id: string;
  subject: SubjectKey;
  text: string;
  reviewed: boolean;
};

type Chapter = {
  subject: SubjectKey;
  number: number;
  part: string;
  title: string;
  priority: "高频" | "重点" | "核心计算";
  points: string[];
};

type ChapterProfile = {
  minutes: number;
  mode: string;
  entities: string;
};

type PhaseName = "系统学习" | "强化巩固" | "真题模考" | "冲刺" | "抱佛脚" | "临考抢救";

type AdaptivePlan = {
  totalDays: number;
  studyDay: number;
  phase: PhaseName;
  phaseIndex: number;
  phaseDay: number;
  phaseDays: [number, number, number, number];
  referenceWeek: number;
  cram: boolean;
  tooLate: boolean;
  tasks: StudyTask[];
};

const STUDY_START = new Date("2026-08-01T00:00:00+08:00");
const TOTAL_STUDY_DAYS = 106;
const MIN_PLAN_DAYS = 75;
const MIN_CRAM_DAYS = 21;

const STORAGE = {
  checks: "zjjjs-study-checks",
  logs: "zjjjs-study-logs",
  notes: "zjjjs-weak-notes",
  exam: "zjjjs-exam-date",
  planStart: "zjjjs-plan-start",
};

const subjectMeta = {
  basis: {
    short: "经济基础",
    name: "经济基础知识",
    target: 120,
    color: "#1f5d4d",
  },
  building: {
    short: "建筑与房地产",
    name: "建筑与房地产经济",
    target: 100,
    color: "#e36f47",
  },
};

const chapterCatalog: Chapter[] = [
  { subject: "basis", number: 1, part: "经济学基础", title: "社会主义基本经济制度", priority: "重点", points: ["所有制结构、收入分配制度与社会主义市场经济体制", "公有制主体地位和国有经济主导作用的判断", "按劳分配、按生产要素分配及共同富裕"] },
  { subject: "basis", number: 2, part: "经济学基础", title: "市场需求、供给与均衡价格", priority: "高频", points: ["需求和供给的变动与曲线移动", "均衡价格、最高限价和最低保护价格", "需求价格弹性、收入弹性、交叉弹性的计算与应用"] },
  { subject: "basis", number: 3, part: "经济学基础", title: "生产和成本理论", priority: "高频", points: ["生产函数、边际产量与边际报酬递减规律", "固定成本、可变成本及各类短期成本曲线", "利润最大化原则：边际收益等于边际成本"] },
  { subject: "basis", number: 4, part: "经济学基础", title: "市场结构理论", priority: "高频", points: ["完全竞争、垄断竞争、寡头和完全垄断的特征", "不同市场结构下的需求曲线与产量决策", "价格歧视、寡头模型和企业定价行为"] },
  { subject: "basis", number: 5, part: "经济学基础", title: "生产要素市场理论", priority: "重点", points: ["生产者使用要素的原则与派生需求", "边际物质产品、边际收益产品和边际要素成本", "劳动、土地与资本供给曲线的特点"] },
  { subject: "basis", number: 6, part: "经济学基础", title: "市场失灵和政府干预", priority: "高频", points: ["垄断、外部性、公共物品和信息不对称", "资源最优配置与帕累托最优条件", "税收、补贴、产权安排和政府管制的适用场景"] },
  { subject: "basis", number: 7, part: "经济学基础", title: "国民收入核算和简单宏观经济模型", priority: "高频", points: ["GDP三种核算方法及国民经济恒等式", "消费、储蓄与投资函数", "投资乘数和均衡国民收入计算"] },
  { subject: "basis", number: 8, part: "经济学基础", title: "经济增长和经济发展理论", priority: "重点", points: ["经济增长因素分解与全要素生产率", "经济周期的类型与阶段", "经济发展核心、可持续发展与新发展理念"] },
  { subject: "basis", number: 9, part: "经济学基础", title: "价格总水平和就业、失业", priority: "高频", points: ["价格总水平指标及其变动效应", "需求拉上、成本推进等通货膨胀类型", "就业和失业统计、奥肯定律与菲利普斯曲线"] },
  { subject: "basis", number: 10, part: "经济学基础", title: "国际贸易理论和政策", priority: "重点", points: ["绝对优势、比较优势和要素禀赋理论", "关税与非关税壁垒的影响", "倾销、反倾销和世界贸易组织基本原则"] },
  { subject: "basis", number: 11, part: "财政", title: "公共物品与财政职能", priority: "高频", points: ["公共物品的非竞争性与非排他性", "市场与政府的经济活动范围", "资源配置、收入分配和经济稳定发展职能"] },
  { subject: "basis", number: 12, part: "财政", title: "财政支出", priority: "高频", points: ["财政支出规模、结构和增长理论", "购买性支出与转移性支出的经济影响", "财政支出绩效评价原则、指标和方法"] },
  { subject: "basis", number: 13, part: "财政", title: "财政收入", priority: "高频", points: ["税收、社会缴款、赠与等收入形式", "税负转嫁方式及影响因素", "国债功能、负担、限度和制度"] },
  { subject: "basis", number: 14, part: "财政", title: "税收制度", priority: "高频", points: ["税制要素与税收分类", "增值税、消费税和所得税的征税规则", "财产税及税收优惠的易混边界"] },
  { subject: "basis", number: 15, part: "财政", title: "政府预算", priority: "重点", points: ["政府预算职能、原则和分类", "我国政府预算体系与预算管理职权", "预算编制、审查、执行和决算流程"] },
  { subject: "basis", number: 16, part: "财政", title: "财政管理体制", priority: "重点", points: ["财政管理体制内容和分税制原则", "政府间事权、支出责任和收入划分", "财政转移支付的类型与特点"] },
  { subject: "basis", number: 17, part: "财政", title: "财政政策", priority: "高频", points: ["财政政策目标、工具和传导机制", "扩张性、紧缩性与中性财政政策", "自动稳定器、政策乘数及时滞"] },
  { subject: "basis", number: 18, part: "货币与金融", title: "货币供求与货币均衡", priority: "高频", points: ["货币需求理论及影响因素", "货币层次、信用创造和货币供应机制", "货币均衡、通货膨胀成因与治理"] },
  { subject: "basis", number: 19, part: "货币与金融", title: "中央银行与货币政策", priority: "高频", points: ["中央银行职能、业务与资产负债表", "存款准备金、再贴现和公开市场操作", "货币政策目标、中介目标与传导机制"] },
  { subject: "basis", number: 20, part: "货币与金融", title: "商业银行与金融市场", priority: "高频", points: ["商业银行主要业务和经营管理原则", "金融市场结构及金融工具特征", "利率、债券定价和金融市场效率"] },
  { subject: "basis", number: 21, part: "货币与金融", title: "金融风险与金融监管", priority: "高频", points: ["信用、市场、流动性和操作风险", "金融危机类型与传染机制", "监管原则、巴塞尔协议和我国监管体系"] },
  { subject: "basis", number: 22, part: "货币与金融", title: "对外金融关系与政策", priority: "高频", points: ["汇率制度、汇率变动及其经济影响", "国际收支平衡表和失衡调节", "国际储备、国际货币体系和人民币跨境使用"] },
  { subject: "basis", number: 23, part: "统计", title: "统计与统计数据", priority: "重点", points: ["总体、样本、参数和统计量", "分类、顺序、数值型数据的区分", "数据来源、统计调查方式和数据质量"] },
  { subject: "basis", number: 24, part: "统计", title: "描述统计", priority: "高频", points: ["集中趋势：均值、中位数和众数", "离散程度：方差、标准差和离散系数", "分布形态、偏态系数及相关系数"] },
  { subject: "basis", number: 25, part: "统计", title: "抽样调查", priority: "高频", points: ["概率抽样与非概率抽样方法", "简单随机、分层、系统、整群和多阶段抽样", "抽样误差、估计量性质与样本量影响因素"] },
  { subject: "basis", number: 26, part: "统计", title: "回归分析", priority: "高频", points: ["相关关系与因果关系的区别", "一元线性回归模型和最小二乘法", "决定系数、回归系数解释和模型预测"] },
  { subject: "basis", number: 27, part: "统计", title: "时间序列分析", priority: "高频", points: ["时间序列水平分析和速度分析指标", "平均发展水平、平均增长量和平均发展速度", "平滑预测、移动平均及季节因素"] },
  { subject: "basis", number: 28, part: "会计", title: "会计概论", priority: "高频", points: ["会计基本职能、目标和会计信息使用者", "基本假设、会计基础和信息质量要求", "会计要素、计量属性与会计等式"] },
  { subject: "basis", number: 29, part: "会计", title: "会计循环", priority: "重点", points: ["账户结构、借贷记账法和会计分录", "凭证、账簿、试算平衡和财产清查", "权责发生制下的期末调整与结账"] },
  { subject: "basis", number: 30, part: "会计", title: "会计报表", priority: "高频", points: ["资产负债表项目及排列规则", "利润表结构与利润层次", "现金流量表分类和报表勾稽关系"] },
  { subject: "basis", number: 31, part: "会计", title: "财务报表分析", priority: "核心计算", points: ["偿债能力：流动比率、速动比率和资产负债率", "营运能力：周转率及周转天数", "盈利能力：净利率、净资产收益率及杜邦分析"] },
  { subject: "basis", number: 32, part: "会计", title: "政府会计", priority: "重点", points: ["预算会计与财务会计适度分离并相互衔接", "政府会计要素及确认计量", "政府决算报告与财务报告的区别"] },
  { subject: "basis", number: 33, part: "法律", title: "法律对经济关系的调整", priority: "重点", points: ["调整经济关系的法律体系", "民商法、经济法与其他部门法的作用", "法律关系主体、客体和内容"] },
  { subject: "basis", number: 34, part: "法律", title: "物权法律制度", priority: "高频", points: ["物权法定、一物一权和公示公信原则", "所有权、用益物权和担保物权", "不动产登记、动产交付及善意取得"] },
  { subject: "basis", number: 35, part: "法律", title: "合同法律制度", priority: "高频", points: ["合同订立、效力、履行和保全", "保证、抵押、质押、留置和定金", "合同变更转让、终止及违约责任"] },
  { subject: "basis", number: 36, part: "法律", title: "公司法律制度", priority: "高频", points: ["有限责任公司与股份有限公司的设立", "股东权利、组织机构及董监高责任", "股权转让、公司合并分立、解散清算"] },
  { subject: "basis", number: 37, part: "法律", title: "其他法律制度", priority: "重点", points: ["专利权、商标权等工业产权规则", "劳动合同订立、解除及经济补偿", "消费者权益、产品质量和反垄断基本制度"] },
  { subject: "building", number: 1, part: "市场与投资", title: "建筑与房地产市场", priority: "高频", points: ["建筑与房地产市场运行机制和市场主体", "房地产需求、供给、价格及市场周期", "建设实施模式、承发包模式与代理关系"] },
  { subject: "building", number: 2, part: "市场与投资", title: "投资项目经济分析与评价方法", priority: "核心计算", points: ["资金时间价值、现金流量与等值计算", "净现值、内部收益率、回收期等评价指标", "盈亏平衡、敏感性和风险分析"] },
  { subject: "building", number: 3, part: "市场与投资", title: "项目策划与可行性研究", priority: "高频", points: ["项目策划内容、程序和房地产开发流程", "可行性研究阶段、内容及市场分析", "财务评价报表、资金筹措和方案比选"] },
  { subject: "building", number: 4, part: "工程管理", title: "建设工程造价构成及计价", priority: "核心计算", points: ["设备工器具、建安工程费和工程建设其他费", "预备费、建设期利息和价差调整", "工程量清单、招标控制价、合同价款与结算"] },
  { subject: "building", number: 5, part: "工程管理", title: "工程网络计划技术", priority: "核心计算", points: ["双代号、单代号网络图绘制规则", "六个时间参数、总时差和自由时差", "关键线路判定与工期—费用优化"] },
  { subject: "building", number: 6, part: "工程管理", title: "建设工程招投标", priority: "高频", points: ["必须招标范围、招标方式和组织形式", "招标、投标、开标、评标和定标程序", "联合体、否决投标、异议投诉及电子招投标"] },
  { subject: "building", number: 7, part: "工程管理", title: "建设工程合同管理", priority: "高频", points: ["勘察、设计、施工和总承包合同核心条款", "工期、质量、价款、变更和索赔管理", "标准合同文本、风险分担与争议解决"] },
  { subject: "building", number: 8, part: "工程管理", title: "建设工程监理", priority: "重点", points: ["监理制度、监理范围和各方责任", "监理合同、规划、实施细则和工作程序", "质量、进度、造价控制及安全管理责任"] },
  { subject: "building", number: 9, part: "工程管理", title: "建设工程风险管理与保险", priority: "重点", points: ["风险识别、估计、评价和应对流程", "风险回避、减轻、转移和自留策略", "建筑工程一切险、安装险及责任保险"] },
  { subject: "building", number: 10, part: "现代建造", title: "建筑信息模型（BIM）与建筑智能化", priority: "重点", points: ["BIM特征、标准体系和模型信息", "设计、施工、运维阶段的BIM应用", "智能建筑系统构成及新一代信息技术融合"] },
  { subject: "building", number: 11, part: "现代建造", title: "绿色建筑", priority: "重点", points: ["绿色建筑内涵、发展理念和政策体系", "安全耐久、健康舒适、资源节约和环境宜居", "评价等级、评分规则及全寿命期管理"] },
  { subject: "building", number: 12, part: "现代建造", title: "装配式建筑", priority: "重点", points: ["装配式混凝土、钢结构和木结构体系", "标准化设计、工厂化生产与装配化施工", "装配率评价、质量控制和效益分析"] },
];

const weeklyPlan = [
  {
    week: 1,
    start: "2026-08-01",
    end: "2026-08-09",
    dates: "8.1—8.9 · Day 1—9",
    phase: "系统学习",
    basis: "第1—5章：基本制度、供需、生产成本、市场结构、要素市场",
    building: "第1—2章：市场运行＋投资经济评价",
    target: "完成开篇7章；弹性、成本曲线和资金时间价值正确率≥65%",
  },
  {
    week: 2,
    start: "2026-08-10",
    end: "2026-08-16",
    dates: "8.10—8.16 · Day 10—16",
    phase: "系统学习",
    basis: "第6—10章：市场失灵、宏观模型、增长、价格就业、国际贸易",
    building: "第3章：项目策划与可行性研究",
    target: "掌握GDP、乘数、通胀和可研评价框架",
  },
  {
    week: 3,
    start: "2026-08-17",
    end: "2026-08-23",
    dates: "8.17—8.23 · Day 17—23",
    phase: "系统学习",
    basis: "第11—15章：财政职能、支出、收入、税制、政府预算",
    building: "第4章：建设工程造价构成及计价",
    target: "税制与造价构成做成两张对比表，完成1次计算周测",
  },
  {
    week: 4,
    start: "2026-08-24",
    end: "2026-08-30",
    dates: "8.24—8.30 · Day 24—30",
    phase: "系统学习",
    basis: "第16—20章：财政体制、财政政策、货币供求、央行、商业银行",
    building: "第5—6章：网络计划＋工程招投标",
    target: "会算时差、会判关键线路；财政与货币政策不混淆",
  },
  {
    week: 5,
    start: "2026-08-31",
    end: "2026-09-06",
    dates: "8.31—9.6 · Day 31—37",
    phase: "系统学习",
    basis: "第21—25章：金融风险、对外金融、统计数据、描述统计、抽样",
    building: "第7—8章：合同管理＋建设工程监理",
    target: "完成统计公式表与合同程序时间轴",
  },
  {
    week: 6,
    start: "2026-09-07",
    end: "2026-09-13",
    dates: "9.7—9.13 · Day 38—44",
    phase: "系统学习",
    basis: "第26—31章：回归、时间序列、会计概论、循环、报表、财务分析",
    building: "第9—10章：风险保险＋BIM与智能化",
    target: "集中突破回归、时间序列和财务指标计算",
  },
  {
    week: 7,
    start: "2026-09-14",
    end: "2026-09-20",
    dates: "9.14—9.20 · Day 45—51",
    phase: "系统学习",
    basis: "第32—37章：政府会计＋法律六章",
    building: "第11—12章：绿色建筑＋装配式建筑",
    target: "49章第一轮全部结束，未完成章节不带入强化期",
  },
  {
    week: 8,
    start: "2026-09-21",
    end: "2026-09-27",
    dates: "9.21—9.27 · Day 52—58",
    phase: "强化巩固",
    basis: "第1—10章：曲线、弹性、成本、市场结构、宏观模型专题",
    building: "第2—3章：投资评价＋可行性研究案例",
    target: "高频计算题二刷，专题正确率达到75%",
  },
  {
    week: 9,
    start: "2026-09-28",
    end: "2026-10-04",
    dates: "9.28—10.4 · Day 59—65",
    phase: "强化巩固",
    basis: "第11—22章：财政＋货币金融专题",
    building: "第4—5章：造价计价＋网络计划计算",
    target: "熟练识别政策工具和公式适用场景",
  },
  {
    week: 10,
    start: "2026-10-05",
    end: "2026-10-11",
    dates: "10.5—10.11 · Day 66—72",
    phase: "强化巩固",
    basis: "第23—32章：统计＋会计专题",
    building: "第6—9章：招投标、合同、监理、风险保险",
    target: "计算题与程序题专题正确率达到80%",
  },
  {
    week: 11,
    start: "2026-10-12",
    end: "2026-10-18",
    dates: "10.12—10.18 · Day 73—79",
    phase: "强化巩固",
    basis: "第33—37章：物权、合同、公司及其他法律制度",
    building: "第1、10—12章：市场、BIM、绿色与装配式",
    target: "第二轮结束；两科各完成1套综合卷并完整复盘",
  },
  {
    week: 12,
    start: "2026-10-19",
    end: "2026-10-25",
    dates: "10.19—10.25 · Day 80—86",
    phase: "真题模考",
    basis: "近年真题2套＋错因统计",
    building: "近年真题2套＋案例题拆解",
    target: "严格限时；每套卷用同等时间复盘",
  },
  {
    week: 13,
    start: "2026-10-26",
    end: "2026-11-01",
    dates: "10.26—11.1 · Day 87—93",
    phase: "真题模考",
    basis: "真题/高质量模拟3套＋机考节奏",
    building: "真题/高质量模拟3套＋计算速度",
    target: "两科成绩稳定90+，多选题形成保守策略",
  },
  {
    week: 14,
    start: "2026-11-02",
    end: "2026-11-08",
    dates: "11.2—11.8 · Day 94—100",
    phase: "冲刺",
    basis: "错题清零＋高频数字、主体、期限",
    building: "公式清单＋程序节点＋案例易错点",
    target: "完成2次双科连考，成绩稳定100分左右",
  },
  {
    week: 15,
    start: "2026-11-09",
    end: "2026-11-14",
    dates: "11.9—11.14 · Day 101—106",
    phase: "冲刺",
    basis: "错题、对比表和高频考点轻量回顾",
    building: "公式、流程和典型案例轻量回顾",
    target: "11月14日停止高强度刷题，调整作息稳定迎考",
  },
];

const chapterMinuteOverrides: Record<string, number> = {
  "basis-2": 120,
  "basis-3": 105,
  "basis-7": 120,
  "basis-14": 120,
  "basis-18": 105,
  "basis-20": 105,
  "basis-24": 105,
  "basis-25": 105,
  "basis-26": 105,
  "basis-27": 120,
  "basis-29": 105,
  "basis-31": 135,
  "basis-34": 105,
  "basis-35": 120,
  "basis-36": 105,
  "basis-37": 105,
  "building-1": 105,
  "building-2": 180,
  "building-3": 120,
  "building-4": 180,
  "building-5": 180,
  "building-6": 135,
  "building-7": 135,
  "building-8": 105,
  "building-9": 105,
  "building-10": 105,
  "building-11": 90,
  "building-12": 105,
};

const partProfiles: Record<string, Omit<ChapterProfile, "minutes">> = {
  经济学基础: { mode: "理解＋图形＋计算", entities: "消费者、生产者与政府" },
  财政: { mode: "制度对比＋主体程序", entities: "财政部门、税务机关与各级政府" },
  货币与金融: { mode: "工具辨析＋传导链条", entities: "中央银行、商业银行与监管机构" },
  统计: { mode: "公式理解＋指标辨析", entities: "调查者、总体、样本与数据使用者" },
  会计: { mode: "规则理解＋报表计算", entities: "会计主体、管理者与报表使用者" },
  法律: { mode: "权利义务＋主体程序", entities: "权利人、合同当事人与公司主体" },
  市场与投资: { mode: "案例理解＋投资计算", entities: "投资人、建设单位与市场参与方" },
  工程管理: { mode: "主体程序＋计算案例", entities: "建设、施工、监理与招投标主体" },
  现代建造: { mode: "框架指标＋场景应用", entities: "建设、设计、施工与运维主体" },
};

const firstPassBatches = [
  { start: 1, end: 9, chapters: ["basis-1", "basis-2", "building-1", "basis-3", "building-2", "basis-4", "basis-5"] },
  { start: 10, end: 16, chapters: ["basis-6", "basis-7", "building-3", "basis-8", "basis-9", "basis-10"] },
  { start: 17, end: 23, chapters: ["basis-11", "basis-12", "building-4", "basis-13", "basis-14", "basis-15"] },
  { start: 24, end: 30, chapters: ["basis-16", "building-5", "basis-17", "basis-18", "building-6", "basis-19", "basis-20"] },
  { start: 31, end: 37, chapters: ["basis-21", "building-7", "basis-22", "basis-23", "building-8", "basis-24", "basis-25"] },
  { start: 38, end: 44, chapters: ["basis-26", "building-9", "basis-27", "basis-28", "building-10", "basis-29", "basis-30", "basis-31"] },
  { start: 45, end: 51, chapters: ["basis-32", "building-11", "basis-33", "basis-34", "building-12", "basis-35", "basis-36", "basis-37"] },
] as const;

function chapterKey(chapter: Chapter) {
  return `${chapter.subject}-${chapter.number}`;
}

function chapterProfile(chapter: Chapter): ChapterProfile {
  const defaultMinutes =
    chapter.priority === "核心计算"
      ? 150
      : chapter.priority === "高频"
        ? 90
        : 75;
  const partProfile = partProfiles[chapter.part];
  return {
    minutes:
      chapterMinuteOverrides[chapterKey(chapter)] ??
      defaultMinutes + (chapter.subject === "building" ? 15 : 0),
    mode:
      chapter.priority === "核心计算"
        ? "公式推导＋计算训练＋场景判断"
        : partProfile.mode,
    entities: partProfile.entities,
  };
}

function chapterLabel(chapter: Chapter) {
  return `${chapter.subject === "basis" ? "经济基础" : "专业"}第${chapter.number}章`;
}

function dateAtPlanDay(start: Date, studyDay: number) {
  const date = new Date(start);
  date.setDate(date.getDate() + studyDay - 1);
  return date;
}

function baseCapacityForDate(date: Date) {
  const weekday = date.getDay();
  if (weekday === 0 || weekday === 6) return 210;
  if (weekday === 5) return 90;
  return 120;
}

function scaledBatchRanges(firstPassDays: number) {
  let previousEnd = 0;
  return firstPassBatches.map((batch, index) => {
    const remainingBatches = firstPassBatches.length - index - 1;
    const proportionalEnd = Math.round((batch.end / 51) * firstPassDays);
    const end =
      index === firstPassBatches.length - 1
        ? firstPassDays
        : Math.max(
            previousEnd + 1,
            Math.min(firstPassDays - remainingBatches, proportionalEnd),
          );
    const range = { start: previousEnd + 1, end };
    previousEnd = end;
    return range;
  });
}

function buildFirstPassSchedule(
  firstPassDays = 51,
  planStart = STUDY_START,
  signature = "106",
) {
  const scheduleBatches =
    firstPassDays < 51
      ? [{ start: 1, end: firstPassDays, chapters: firstPassBatches.flatMap((batch) => batch.chapters) }]
      : [...firstPassBatches];
  const batchRanges =
    firstPassDays < 51
      ? [{ start: 1, end: firstPassDays }]
      : scaledBatchRanges(firstPassDays);
  const batchStates = scheduleBatches.map((batch) =>
    batch.chapters.map((key) => {
      const chapter = chapterCatalog.find((item) => chapterKey(item) === key);
      if (!chapter) throw new Error(`缺少章节：${key}`);
      return { chapter, assigned: 0, segment: 0 };
    }),
  );
  const schedule = new Map<number, StudyTask[]>();
  const completed: Array<{ chapter: Chapter; day: number }> = [];

  for (let studyDay = 1; studyDay <= firstPassDays; studyDay += 1) {
    const batchIndex = batchRanges.findIndex(
      (range) => studyDay >= range.start && studyDay <= range.end,
    );
    const batchRange = batchRanges[batchIndex];
    const states = batchStates[batchIndex];
    let cursor = states.findIndex(
      (state) => state.assigned < chapterProfile(state.chapter).minutes,
    );
    if (cursor < 0) cursor = states.length;
    const due = completed.filter(({ day }) => [1, 3, 7].includes(studyDay - day));
    const reviewMinutes = due.length ? 15 : 0;
    const batchMinutes = states.reduce(
      (sum, state) => sum + chapterProfile(state.chapter).minutes,
      0,
    );
    let batchBaseCapacity = 0;
    for (let day = batchRange.start; day <= batchRange.end; day += 1) {
      batchBaseCapacity += baseCapacityForDate(dateAtPlanDay(planStart, day));
    }
    const batchDayCount = batchRange.end - batchRange.start + 1;
    const intensity =
      firstPassDays >= 51
        ? 1
        : Math.max(
            1,
            ((batchMinutes + batchDayCount * 20) * 1.12) / batchBaseCapacity,
          );
    const dayCapacity =
      Math.ceil(
        (baseCapacityForDate(dateAtPlanDay(planStart, studyDay)) * intensity) /
          5,
      ) * 5;
    let remaining = dayCapacity - reviewMinutes;
    const tasks: StudyTask[] = [];

    while (cursor < states.length && remaining >= 25) {
      const state = states[cursor];
      const profile = chapterProfile(state.chapter);
      const chapterRemaining = profile.minutes - state.assigned;
      let minutes = Math.min(75, chapterRemaining, remaining);
      const remainderAfter = chapterRemaining - minutes;
      if (remainderAfter > 0 && remainderAfter < 25) {
        const adjusted = chapterRemaining - 25;
        if (adjusted >= 25 && adjusted <= remaining) minutes = adjusted;
        else break;
      }
      if (minutes < 25) break;

      const pointStart = Math.floor(
        (state.assigned * state.chapter.points.length) / profile.minutes,
      );
      state.assigned += minutes;
      state.segment += 1;
      const completedNow = state.assigned === profile.minutes;
      const pointEnd = Math.max(
        pointStart + 1,
        Math.ceil((state.assigned * state.chapter.points.length) / profile.minutes),
      );
      const suffix =
        state.segment === 1 && completedNow
          ? ""
          : state.segment === 1
            ? "（上）"
            : completedNow
              ? "（收尾）"
              : "（续）";
      tasks.push({
        id: `p${signature}-d${studyDay}-${chapterKey(state.chapter)}-u${state.segment}`,
        subject: state.chapter.subject,
        title: `${chapterLabel(state.chapter)} ${state.chapter.title}${suffix}`,
        detail: `${profile.mode}｜关联主体：${profile.entities}｜${state.chapter.points.slice(pointStart, pointEnd).join("；")}`,
        minutes,
      });
      remaining -= minutes;
      if (completedNow) {
        completed.push({ chapter: state.chapter, day: studyDay });
        cursor += 1;
      }
    }

    if (due.length) {
      const subjects = new Set(due.map(({ chapter }) => chapter.subject));
      tasks.push({
        id: `p${signature}-d${studyDay}-spaced-review`,
        subject: subjects.size === 1 ? due[0].chapter.subject : "basis",
        title: `1·3·7 回顾：${due.map(({ chapter }) => chapterLabel(chapter)).join("、")}`,
        detail: "闭书复述框架，再核对主体、条件、程序和公式场景",
        minutes: reviewMinutes,
      });
    }

    if (remaining >= 20) {
      const anchor = tasks.find((task) => task.id.includes("-u"));
      tasks.push({
        id: `p${signature}-d${studyDay}-practice`,
        subject: anchor?.subject ?? "basis",
        title: cursor < states.length ? "当日章节题巩固" : "本周章节查漏补缺",
        detail:
          cursor < states.length
            ? "完成对应章节题，记录错因而不是抄题"
            : "对照本周章节清单补齐薄弱点，未掌握内容进入错题回炉",
        minutes: Math.min(remaining, 40),
      });
    }

    schedule.set(studyDay, tasks);
    if (
      studyDay === batchRange.end &&
      states.some(
        (state) => state.assigned !== chapterProfile(state.chapter).minutes,
      )
    ) {
      throw new Error(
        firstPassDays < 51
          ? "压缩计划未能在首轮期限内完成全部章节"
          : `第${batchIndex + 1}周章节未能按时完成`,
      );
    }
  }

  if (completed.length !== chapterCatalog.length) {
    throw new Error(`第一轮章节未能在 Day ${firstPassDays} 前完成`);
  }
  return schedule;
}

const phaseDefinitions = [
  { name: "系统学习" as const, note: "49章全部学完" },
  { name: "强化巩固" as const, note: "专题正确率80%" },
  { name: "真题模考" as const, note: "成绩稳定90+" },
  { name: "冲刺" as const, note: "双科冲击100" },
];

function pad(value: number) {
  return String(value).padStart(2, "0");
}

function localDateString(date = new Date()) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

function parseLocalDate(value: string) {
  const [year, month, day] = value.split("-").map(Number);
  return new Date(year, month - 1, day);
}

function calendarDaysBetween(start: Date, end: Date) {
  const startUtc = Date.UTC(start.getFullYear(), start.getMonth(), start.getDate());
  const endUtc = Date.UTC(end.getFullYear(), end.getMonth(), end.getDate());
  return Math.floor((endUtc - startUtc) / 86400000);
}

function allocatePhaseDays(totalDays: number): [number, number, number, number] {
  const firstPass = Math.round((totalDays * 51) / TOTAL_STUDY_DAYS);
  const reinforcement = Math.round((totalDays * 28) / TOTAL_STUDY_DAYS);
  const mock = Math.round((totalDays * 14) / TOTAL_STUDY_DAYS);
  return [firstPass, reinforcement, mock, totalDays - firstPass - reinforcement - mock];
}

function dynamicPhaseRanges(phaseDays: [number, number, number, number]) {
  let cursor = 1;
  return phaseDefinitions.map((phase, index) => {
    const start = cursor;
    const end = cursor + phaseDays[index] - 1;
    cursor = end + 1;
    return { ...phase, weeks: `Day ${start}—${end}` };
  });
}

function cramTasks(now: Date, signature: string): StudyTask[] {
  const weekday = now.getDay();
  const weekend = weekday === 0 || weekday === 6;
  const friday = weekday === 5;
  const primaryBuilding = weekday === 0 || weekday === 2 || weekday === 4;
  const primary: SubjectKey = primaryBuilding ? "building" : "basis";
  const secondary: SubjectKey = primaryBuilding ? "basis" : "building";
  const mainMinutes = weekend ? 90 : friday ? 50 : 70;
  const reviewMinutes = weekend ? 75 : friday ? 30 : 45;
  const tasks: StudyTask[] = [
    {
      id: `cram-${signature}-${localDateString(now)}-main`,
      subject: primary,
      title: primaryBuilding ? "专业课高频计算与程序速攻" : "经济基础高频考点速攻",
      detail: "只抓高频章节、必背主体期限和最常考公式，不再追求完整覆盖",
      minutes: mainMinutes,
    },
    {
      id: `cram-${signature}-${localDateString(now)}-review`,
      subject: secondary,
      title: "真题错项与公式清单回炉",
      detail: "先做近年真题，再按错因回看对应考点；不会的内容当天闭环",
      minutes: reviewMinutes,
    },
  ];
  if (weekend) {
    tasks.push({
      id: `cram-${signature}-${localDateString(now)}-mock`,
      subject: primary,
      title: "限时半套卷或案例串练",
      detail: "用考试节奏训练取舍，完成后只复盘高价值错误",
      minutes: 45,
    });
  }
  return tasks;
}

function lastResortTasks(now: Date, signature: string): StudyTask[] {
  return [
    {
      id: `last-resort-${signature}-${localDateString(now)}-mock`,
      subject: "basis",
      title: "先做一套近年真题，判断是否继续参考",
      detail: "严格计时，只确认当前分数、题型和最明显短板；不再制定完整章节计划",
      minutes: 140,
    },
    {
      id: `last-resort-${signature}-${localDateString(now)}-list`,
      subject: "building",
      title: "只保留公式、主体期限与高频错项",
      detail: "如果仍决定参加，只看能直接换分的清单；建议优先调整考试日期",
      minutes: 45,
    },
  ];
}

function reinforcementTasks(
  studyDay: number,
  weekday: number,
  plan: (typeof weeklyPlan)[number],
): StudyTask[] {
  const id = `d${studyDay}`;
  const templates: Record<number, StudyTask[]> = {
    1: [
      { id: `${id}-basis-topic`, subject: "basis", title: plan.basis, detail: "按知识链重组考点，先闭书输出再做专题题", minutes: 90 },
      { id: `${id}-building-recall`, subject: "building", title: "专业课1·3·7回顾", detail: "核对公式场景、单位和责任主体", minutes: 30 },
    ],
    2: [
      { id: `${id}-building-topic`, subject: "building", title: plan.building, detail: "案例拆解＋计算或程序题专项", minutes: 90 },
      { id: `${id}-basis-recall`, subject: "basis", title: "经济基础易混点回顾", detail: "主体、工具、条件和期限做对比", minutes: 30 },
    ],
    3: [
      { id: `${id}-basis-drill`, subject: "basis", title: `${plan.basis}｜专题训练`, detail: "完成30道题并按概念、计算、审题归因", minutes: 90 },
      { id: `${id}-basis-map`, subject: "basis", title: "主体与部门关系图", detail: "画出本专题涉及主体、职能、权利和传导关系", minutes: 30 },
    ],
    4: [
      { id: `${id}-building-case`, subject: "building", title: `${plan.building}｜案例训练`, detail: "先判断主体和程序，再选择公式并计算", minutes: 90 },
      { id: `${id}-formula`, subject: "building", title: "公式与程序默写", detail: "写明适用条件、单位、顺序和常见陷阱", minutes: 30 },
    ],
    5: [
      { id: `${id}-errors`, subject: "basis", title: "双科错题重做", detail: "遮住答案重做，只保留仍会犯错的题", minutes: 60 },
      { id: `${id}-acceptance`, subject: "building", title: "本周专题验收", detail: plan.target, minutes: 30 },
    ],
    6: [
      { id: `${id}-basis-deep`, subject: "basis", title: `${plan.basis}｜综合训练`, detail: "限时训练、订正和知识链复述连续完成", minutes: 120 },
      { id: `${id}-building-review`, subject: "building", title: "专业课案例回炉", detail: plan.building, minutes: 60 },
    ],
    0: [
      { id: `${id}-building-deep`, subject: "building", title: `${plan.building}｜深度训练`, detail: "计算、程序和案例完整走一遍", minutes: 120 },
      { id: `${id}-weekly-review`, subject: "basis", title: "周复盘与下周计划", detail: plan.target, minutes: 60 },
    ],
  };
  return templates[weekday];
}

function mockTasks(
  studyDay: number,
  weekday: number,
  plan: (typeof weeklyPlan)[number],
): StudyTask[] {
  const id = `d${studyDay}`;
  const templates: Record<number, StudyTask[]> = {
    1: [{ id: `${id}-basis-mock`, subject: "basis", title: "经济基础限时套卷", detail: plan.basis, minutes: 140 }],
    2: [
      { id: `${id}-basis-review`, subject: "basis", title: "经济基础整卷复盘", detail: "统计知识漏洞、审题失误和时间分配", minutes: 90 },
      { id: `${id}-building-warmup`, subject: "building", title: "专业课公式热身", detail: "公式场景、单位和计算器操作", minutes: 30 },
    ],
    3: [{ id: `${id}-building-mock`, subject: "building", title: "专业课限时套卷", detail: plan.building, minutes: 140 }],
    4: [
      { id: `${id}-building-review`, subject: "building", title: "专业课整卷复盘", detail: "按主体、程序、公式和案例拆解错因", minutes: 90 },
      { id: `${id}-basis-choice`, subject: "basis", title: "经济基础多选题策略", detail: "练习保守选择和不确定项取舍", minutes: 30 },
    ],
    5: [{ id: `${id}-weakness`, subject: "basis", title: "双科薄弱专题补洞", detail: "只处理本周套卷暴露的前三个问题", minutes: 90 }],
    6: [
      { id: `${id}-combined`, subject: "basis", title: "双科连考或补充套卷", detail: "模拟真实机考节奏，中途不查资料", minutes: 180 },
    ],
    0: [
      { id: `${id}-weekly-errors`, subject: "building", title: "错题二次作答", detail: "隔离答案重新作答并说明每个选项", minutes: 90 },
      { id: `${id}-weekly-score`, subject: "basis", title: "周成绩复盘", detail: plan.target, minutes: 45 },
    ],
  };
  return templates[weekday];
}

function sprintTasks(
  studyDay: number,
  weekday: number,
  plan: (typeof weeklyPlan)[number],
): StudyTask[] {
  const id = `d${studyDay}`;
  const primaryBuilding = weekday === 2 || weekday === 4 || weekday === 0;
  const primary: SubjectKey = primaryBuilding ? "building" : "basis";
  const topic = primaryBuilding ? plan.building : plan.basis;
  const isWeekend = weekday === 0 || weekday === 6;
  return [
    {
      id: `${id}-sprint-main`,
      subject: primary,
      title: topic,
      detail: "只看高频清单、错题和已做过的典型题，不再扩展新资料",
      minutes: isWeekend ? 90 : 60,
    },
    {
      id: `${id}-sprint-recall`,
      subject: primaryBuilding ? "basis" : "building",
      title: "闭书轻量回顾",
      detail: weekday === 6 ? plan.target : "复述主体、期限、公式场景和易错边界",
      minutes: isWeekend ? 45 : 30,
    },
  ];
}

function buildAdaptivePlan(
  now: Date,
  examDateValue: string,
  planStartValue: string,
): AdaptivePlan {
  const planStart = parseLocalDate(planStartValue);
  const examDate = parseLocalDate(examDateValue);
  const totalDays = Math.max(0, calendarDaysBetween(planStart, examDate));
  const tooLate = totalDays < MIN_CRAM_DAYS;
  const cram = !tooLate && totalDays < MIN_PLAN_DAYS;
  const signature = `${planStartValue}-${examDateValue}`;
  const studyDay =
    now < planStart
      ? 0
      : Math.max(1, Math.min(Math.max(totalDays, 1), calendarDaysBetween(planStart, now) + 1));

  if (tooLate) {
    return {
      totalDays,
      studyDay,
      phase: "临考抢救",
      phaseIndex: 5,
      phaseDay: studyDay,
      phaseDays: [0, 0, 0, 0],
      referenceWeek: 15,
      cram: false,
      tooLate: true,
      tasks: lastResortTasks(now, signature),
    };
  }

  if (cram) {
    return {
      totalDays,
      studyDay,
      phase: "抱佛脚",
      phaseIndex: 4,
      phaseDay: studyDay,
      phaseDays: [0, 0, 0, 0],
      referenceWeek: 15,
      cram: true,
      tooLate: false,
      tasks: cramTasks(now, signature),
    };
  }

  const phaseDays = allocatePhaseDays(totalDays);
  const [firstPassDays, reinforcementDays, mockDays] = phaseDays;
  const boundaries = [
    firstPassDays,
    firstPassDays + reinforcementDays,
    firstPassDays + reinforcementDays + mockDays,
    totalDays,
  ];
  const phaseIndex = boundaries.findIndex((end) => studyDay <= end);
  const normalizedPhaseIndex = Math.max(0, phaseIndex);
  const phaseStart = normalizedPhaseIndex === 0 ? 1 : boundaries[normalizedPhaseIndex - 1] + 1;
  const phaseDay = Math.max(1, studyDay - phaseStart + 1);
  let referenceWeek = 1;
  let tasks: StudyTask[];

  if (studyDay === 0) {
    tasks = [
      { id: `p${signature}-launch-outline`, subject: "basis", title: "浏览两科教材目录", detail: "标记熟悉、陌生、计算和主体程序类章节", minutes: 35 },
      { id: `p${signature}-launch-test`, subject: "building", title: "完成一次摸底小测", detail: "不用在意分数，只定位薄弱点", minutes: 45 },
      { id: `p${signature}-launch-system`, subject: "basis", title: "准备错题与公式记录", detail: "只记错因、公式场景和易混项", minutes: 25 },
    ];
  } else if (normalizedPhaseIndex === 0) {
    tasks = buildFirstPassSchedule(firstPassDays, planStart, signature).get(studyDay) ?? [];
    referenceWeek = Math.min(7, Math.max(1, Math.ceil((studyDay * 7) / firstPassDays)));
  } else {
    const weekday = now.getDay();
    const referenceGroups = [
      weeklyPlan.slice(7, 11),
      weeklyPlan.slice(11, 13),
      weeklyPlan.slice(13, 15),
    ];
    const group = referenceGroups[normalizedPhaseIndex - 1];
    const phaseLength = phaseDays[normalizedPhaseIndex];
    const groupIndex = Math.min(
      group.length - 1,
      Math.floor(((phaseDay - 1) * group.length) / phaseLength),
    );
    const reference = group[groupIndex];
    referenceWeek = reference.week;
    const phaseTasks =
      normalizedPhaseIndex === 1
        ? reinforcementTasks(studyDay, weekday, reference)
        : normalizedPhaseIndex === 2
          ? mockTasks(studyDay, weekday, reference)
          : sprintTasks(studyDay, weekday, reference);
    tasks = phaseTasks.map((task) => ({
      ...task,
      id: `p${signature}-${task.id}`,
    }));
  }

  return {
    totalDays,
    studyDay,
    phase: phaseDefinitions[normalizedPhaseIndex].name,
    phaseIndex: normalizedPhaseIndex,
    phaseDay,
    phaseDays,
    referenceWeek,
    cram: false,
    tooLate: false,
    tasks,
  };
}

function formatMinutes(minutes: number) {
  if (minutes < 60) return `${minutes} 分钟`;
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  return rest ? `${hours} 小时 ${rest} 分` : `${hours} 小时`;
}

export default function Home() {
  const [hydrated, setHydrated] = useState(false);
  const [now] = useState(() => new Date());
  const [checks, setChecks] = useState<Record<string, boolean>>({});
  const [logs, setLogs] = useState<StudyLog[]>([]);
  const [notes, setNotes] = useState<WeakNote[]>([]);
  const [examDate, setExamDate] = useState("2026-11-15");
  const [planStart, setPlanStart] = useState(() =>
    localDateString(new Date(Math.max(STUDY_START.getTime(), Date.now()))),
  );
  const [planFilter, setPlanFilter] = useState<"all" | SubjectKey>("all");
  const [logSubject, setLogSubject] = useState<SubjectKey>("basis");
  const [logMinutes, setLogMinutes] = useState(60);
  const [logQuestions, setLogQuestions] = useState(20);
  const [logAccuracy, setLogAccuracy] = useState(70);
  const [noteText, setNoteText] = useState("");
  const [noteSubject, setNoteSubject] = useState<SubjectKey>("basis");
  const [timerSeconds, setTimerSeconds] = useState(25 * 60);
  const [timerRunning, setTimerRunning] = useState(false);
  const [chapterSubject, setChapterSubject] = useState<SubjectKey>("basis");
  const [chapterPart, setChapterPart] = useState("全部");
  const [chapterSearch, setChapterSearch] = useState("");

  const adaptivePlan = useMemo(
    () => buildAdaptivePlan(now, examDate, planStart),
    [now, examDate, planStart],
  );
  const studyDay = adaptivePlan.studyDay;
  const currentWeek = adaptivePlan.referenceWeek;
  const planWeek = Math.max(1, Math.ceil(Math.max(studyDay, 1) / 7));
  const todayTasks = adaptivePlan.tasks;
  const phaseRanges = adaptivePlan.cram || adaptivePlan.tooLate
    ? []
    : dynamicPhaseRanges(adaptivePlan.phaseDays);
  const chapterParts = [
    "全部",
    ...Array.from(
      new Set(
        chapterCatalog
          .filter((chapter) => chapter.subject === chapterSubject)
          .map((chapter) => chapter.part),
      ),
    ),
  ];
  const filteredChapters = chapterCatalog.filter((chapter) => {
    const inSubject = chapter.subject === chapterSubject;
    const inPart = chapterPart === "全部" || chapter.part === chapterPart;
    const query = chapterSearch.trim().toLowerCase();
    const inSearch =
      !query ||
      chapter.title.toLowerCase().includes(query) ||
      chapter.points.some((point) => point.toLowerCase().includes(query));
    return inSubject && inPart && inSearch;
  });

  useEffect(() => {
    const frame = window.requestAnimationFrame(() => {
      try {
        setChecks(JSON.parse(localStorage.getItem(STORAGE.checks) || "{}"));
        setLogs(JSON.parse(localStorage.getItem(STORAGE.logs) || "[]"));
        setNotes(JSON.parse(localStorage.getItem(STORAGE.notes) || "[]"));
        setExamDate(localStorage.getItem(STORAGE.exam) || "2026-11-15");
        const savedPlanStart = localStorage.getItem(STORAGE.planStart);
        if (savedPlanStart) setPlanStart(savedPlanStart);
      } catch {
        // A malformed local record should never block the study plan.
      }
      setHydrated(true);
    });
    return () => window.cancelAnimationFrame(frame);
  }, []);

  useEffect(() => {
    if (!hydrated) return;
    localStorage.setItem(STORAGE.checks, JSON.stringify(checks));
  }, [checks, hydrated]);

  useEffect(() => {
    if (!hydrated) return;
    localStorage.setItem(STORAGE.logs, JSON.stringify(logs));
  }, [logs, hydrated]);

  useEffect(() => {
    if (!hydrated) return;
    localStorage.setItem(STORAGE.notes, JSON.stringify(notes));
  }, [notes, hydrated]);

  useEffect(() => {
    if (!hydrated) return;
    localStorage.setItem(STORAGE.exam, examDate);
  }, [examDate, hydrated]);

  useEffect(() => {
    if (!hydrated) return;
    localStorage.setItem(STORAGE.planStart, planStart);
  }, [planStart, hydrated]);

  useEffect(() => {
    if (!timerRunning) return;
    const timer = window.setInterval(() => {
      setTimerSeconds((value) => {
        if (value <= 1) {
          setTimerRunning(false);
          return 25 * 60;
        }
        return value - 1;
      });
    }, 1000);
    return () => window.clearInterval(timer);
  }, [timerRunning]);

  const exam = parseLocalDate(examDate);
  const daysLeft = Math.max(0, calendarDaysBetween(now, exam));
  const scheduleProgress = Math.min(
    100,
    Math.max(
      0,
      Math.round((studyDay / Math.max(adaptivePlan.totalDays, 1)) * 100),
    ),
  );

  function changeExamDate(value: string) {
    setExamDate(value);
    const availableDays = calendarDaysBetween(
      parseLocalDate(planStart),
      parseLocalDate(value),
    );
    if (availableDays < MIN_CRAM_DAYS) {
      window.alert(
        `当前只有 ${Math.max(0, availableDays)} 天，低于 ${MIN_CRAM_DAYS} 天应急下限，连应急计划都来不及了。建议调整考试日期；若仍参加，只保留临考抢救清单。`,
      );
    } else if (availableDays < MIN_PLAN_DAYS) {
      window.alert(
        `完整复习至少需要 ${MIN_PLAN_DAYS} 天；当前只有 ${Math.max(0, availableDays)} 天，还是抱佛脚吧。已切换为高频考点、公式和真题优先的应急计划。`,
      );
    }
  }

  const totalMinutes = logs.reduce((sum, log) => sum + log.minutes, 0);
  const subjectMinutes = {
    basis: logs
      .filter((log) => log.subject === "basis")
      .reduce((sum, log) => sum + log.minutes, 0),
    building: logs
      .filter((log) => log.subject === "building")
      .reduce((sum, log) => sum + log.minutes, 0),
  };
  const totalQuestions = logs.reduce((sum, log) => sum + log.questions, 0);
  const averageAccuracy = logs.length
    ? Math.round(
        logs.reduce((sum, log) => sum + log.accuracy, 0) / logs.length,
      )
    : 0;
  const todayDone = todayTasks.filter((task) => checks[task.id]).length;
  const todayMinutes = logs
    .filter((log) => log.date === localDateString(now))
    .reduce((sum, log) => sum + log.minutes, 0);

  function addLog(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setLogs((items) => [
      {
        id: `${Date.now()}`,
        date: localDateString(now),
        subject: logSubject,
        minutes: Math.max(1, logMinutes),
        questions: Math.max(0, logQuestions),
        accuracy: Math.min(100, Math.max(0, logAccuracy)),
      },
      ...items,
    ]);
  }

  function addNote(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const text = noteText.trim();
    if (!text) return;
    setNotes((items) => [
      {
        id: `${Date.now()}`,
        subject: noteSubject,
        text,
        reviewed: false,
      },
      ...items,
    ]);
    setNoteText("");
  }

  function scrollToSection(id: string) {
    document.getElementById(id)?.scrollIntoView({ behavior: "smooth" });
  }

  return (
    <main>
      <header className="site-header">
        <button
          className="brand"
          onClick={() => scrollToSection("today")}
          aria-label="返回今日计划"
        >
          <span className="brand-mark">稳</span>
          <span>
            <strong>稳稳上岸</strong>
            <small>2026 中级经济师</small>
          </span>
        </button>
        <nav aria-label="页面导航">
          <button onClick={() => scrollToSection("today")}>今日</button>
          <button onClick={() => scrollToSection("chapters")}>章节</button>
          <button onClick={() => scrollToSection("roadmap")}>路线</button>
          <button onClick={() => scrollToSection("record")}>记录</button>
        </nav>
        <div className="offline-pill">
          <span />
          本机自动保存
        </div>
      </header>

      <section className="hero" id="today">
        <div className="hero-copy">
          <div className="eyebrow">
            <span>{studyDay === 0 ? "明天 Day 01" : `Day ${pad(studyDay)}`}</span>
            第 {planWeek} 周 · {adaptivePlan.phase}
          </div>
          <h1>
            距离考试还有
            <span className="countdown">{daysLeft}</span>
            天
          </h1>
          <p className="hero-lead">
            {adaptivePlan.tooLate
              ? "连应急计划都来不及了：建议调整考试日期；若仍参加，只保留真题摸底和临考抢救清单。"
              : adaptivePlan.cram
                ? "完整复习时间不足，还是抱佛脚吧：只抓高频考点、公式、主体期限和近年真题。"
                : "第一轮先做到“全部学过”，第二轮再做到“真正掌握”。今天按章节负荷完成下面的学习单元，就在正确的节奏上。"}
          </p>

          <div className="schedule-progress">
            <div className="progress-label">
              <span>{adaptivePlan.totalDays}天动态备考进度 · 本机离线计算</span>
              <strong>{scheduleProgress}%</strong>
            </div>
            <div className="progress-track" aria-label={`备考进度${scheduleProgress}%`}>
              <span style={{ width: `${scheduleProgress}%` }} />
            </div>
            <div className="progress-ends">
              <span>{planStart} · 计划起点</span>
              <label className="exam-date-setting">
                目标考试日
                <input
                  type="date"
                  value={examDate}
                  min={localDateString(dateAtPlanDay(now, 2))}
                  onChange={(event) => changeExamDate(event.target.value)}
                />
              </label>
            </div>
          </div>

          <div className="phase-strip" aria-label="备考阶段">
            {adaptivePlan.tooLate ? (
              <div className="active cram-phase" role="alert">
                <small>少于 {MIN_CRAM_DAYS} 天</small>
                <strong>连应急计划都来不及了</strong>
                <span>建议调整考试日期</span>
              </div>
            ) : adaptivePlan.cram ? (
              <div className="active cram-phase" role="alert">
                <small>少于 {MIN_PLAN_DAYS} 天</small>
                <strong>还是抱佛脚吧</strong>
                <span>高频＋公式＋真题优先</span>
              </div>
            ) : phaseRanges.map((phase, index) => (
              <div
                className={index === adaptivePlan.phaseIndex ? "active" : ""}
                key={phase.name}
              >
                <small>{phase.weeks}</small>
                <strong>{phase.name}</strong>
                <span>{phase.note}</span>
              </div>
            ))}
          </div>
        </div>

        <aside className="today-card" aria-label="今日任务">
          <div className="card-tape" />
          <div className="today-heading">
            <div>
              <span className="kicker">TODAY</span>
              <h2>
                {now.getMonth() + 1}月{now.getDate()}日 · {studyDay === 0 ? "开学前准备" : `Day ${pad(studyDay)}`}
              </h2>
            </div>
            <span className="task-count">
              {todayDone}/{todayTasks.length}
            </span>
          </div>

          <div className="task-list">
            {todayTasks.map((task) => (
              <label
                className={`task ${checks[task.id] ? "completed" : ""}`}
                key={task.id}
              >
                <input
                  type="checkbox"
                  checked={Boolean(checks[task.id])}
                  onChange={(event) =>
                    setChecks((items) => ({
                      ...items,
                      [task.id]: event.target.checked,
                    }))
                  }
                />
                <span className="check-box" aria-hidden="true">
                  ✓
                </span>
                <span className="task-copy">
                  <span className={`subject-dot ${task.subject}`} />
                  <strong>{task.title}</strong>
                  <small>{task.detail}</small>
                </span>
                <time>{task.minutes}′</time>
              </label>
            ))}
          </div>

          <div className="focus-row">
            <div>
              <small>专注计时</small>
              <strong>
                {pad(Math.floor(timerSeconds / 60))}:
                {pad(timerSeconds % 60)}
              </strong>
            </div>
            <button
              className={timerRunning ? "pause" : ""}
              onClick={() => setTimerRunning((value) => !value)}
            >
              {timerRunning ? "暂停" : "开始 25 分钟"}
            </button>
            <button
              className="timer-reset"
              onClick={() => {
                setTimerRunning(false);
                setTimerSeconds(25 * 60);
              }}
              aria-label="重置计时器"
            >
              ↻
            </button>
          </div>
        </aside>
      </section>

      <section className="stats-band" aria-label="学习数据">
        <div>
          <span className="stat-number">{(totalMinutes / 60).toFixed(1)}</span>
          <span className="stat-label">累计学习小时</span>
          <small>目标 220 小时</small>
        </div>
        <div>
          <span className="stat-number">{todayMinutes}</span>
          <span className="stat-label">今日学习分钟</span>
          <small>工作日目标 120 分钟</small>
        </div>
        <div>
          <span className="stat-number">{totalQuestions}</span>
          <span className="stat-label">累计刷题</span>
          <small>建议总量 3100—3900 题</small>
        </div>
        <div>
          <span className="stat-number">
            {averageAccuracy ? `${averageAccuracy}%` : "—"}
          </span>
          <span className="stat-label">平均正确率</span>
          <small>强化阶段目标 75%+</small>
        </div>
      </section>

      <section className="subject-section">
        <div className="section-intro">
          <span className="section-number">01</span>
          <div>
            <p className="section-kicker">两科并进</p>
            <h2>时间花在哪里，一眼看清</h2>
          </div>
          <p>
            经济基础范围更广，安排约55%的时间；专业课重公式和案例，安排约45%的时间。
          </p>
        </div>

        <div className="subject-grid">
          {(["basis", "building"] as SubjectKey[]).map((key) => {
            const meta = subjectMeta[key];
            const hours = subjectMinutes[key] / 60;
            const progress = Math.min(100, Math.round((hours / meta.target) * 100));
            return (
              <article className={`subject-card ${key}`} key={key}>
                <div className="subject-title">
                  <span>{key === "basis" ? "A" : "B"}</span>
                  <div>
                    <small>科目 {key === "basis" ? "一" : "二"}</small>
                    <h3>{meta.name}</h3>
                  </div>
                </div>
                <div className="subject-meter">
                  <div
                    className="meter-ring"
                    style={{
                      background: `conic-gradient(${meta.color} ${progress}%, #e6e0d3 ${progress}% 100%)`,
                    }}
                    aria-label={`${meta.short}学习进度${progress}%`}
                  >
                    <span>
                      <strong>{progress}%</strong>
                      已投入
                    </span>
                  </div>
                  <div className="meter-copy">
                    <strong>{hours.toFixed(1)} 小时</strong>
                    <span>目标 {meta.target} 小时</span>
                    <div className="mini-track">
                      <span
                        style={{
                          width: `${progress}%`,
                          background: meta.color,
                        }}
                      />
                    </div>
                  </div>
                </div>
                <div className="subject-advice">
                  <strong>
                    {key === "basis" ? "本阶段抓手" : "本阶段抓手"}
                  </strong>
                  <p>
                    {key === "basis"
                      ? "理解曲线与指标；财政、金融、法律做对比表；每天滚动背诵15分钟。"
                      : "公式写明适用场景和单位；程序类考点抓主体、顺序与时间节点。"}
                  </p>
                </div>
              </article>
            );
          })}
        </div>
      </section>

      <section className="chapter-section" id="chapters">
        <div className="section-intro">
          <span className="section-number">02</span>
          <div>
            <p className="section-kicker">49章知识地图</p>
            <h2>学什么、考什么，逐章展开</h2>
          </div>
          <p>
            经济基础37章、建筑与房地产12章。计划按章节工作量拆分学习单元，并标注关联主体、学习类型和建议时长。
          </p>
        </div>

        <div className="chapter-toolbar">
          <div className="chapter-subject-tabs" role="group" aria-label="选择科目">
            <button
              className={chapterSubject === "basis" ? "active" : ""}
              onClick={() => {
                setChapterSubject("basis");
                setChapterPart("全部");
              }}
            >
              经济基础知识 <span>37章</span>
            </button>
            <button
              className={chapterSubject === "building" ? "active" : ""}
              onClick={() => {
                setChapterSubject("building");
                setChapterPart("全部");
              }}
            >
              建筑与房地产 <span>12章</span>
            </button>
          </div>
          <label className="chapter-search">
            <span>查考点</span>
            <input
              type="search"
              value={chapterSearch}
              onChange={(event) => setChapterSearch(event.target.value)}
              placeholder="例如：弹性、净现值、合同"
            />
          </label>
        </div>

        <div className="chapter-parts" role="group" aria-label="筛选章节模块">
          {chapterParts.map((part) => (
            <button
              className={chapterPart === part ? "active" : ""}
              onClick={() => setChapterPart(part)}
              key={part}
            >
              {part}
            </button>
          ))}
          <span>当前显示 {filteredChapters.length} 章</span>
        </div>

        <div className="chapter-grid">
          {filteredChapters.map((chapter) => {
            const profile = chapterProfile(chapter);
            return (
            <details className="chapter-card" key={`${chapter.subject}-${chapter.number}`}>
              <summary>
                <span className="chapter-index">{pad(chapter.number)}</span>
                <span className="chapter-title">
                  <small>第{chapter.number}章 · {chapter.part}</small>
                  <strong>{chapter.title}</strong>
                </span>
                <span
                  className={`priority-tag ${
                    chapter.priority === "核心计算"
                      ? "calc"
                      : chapter.priority === "高频"
                        ? "hot"
                        : "key"
                  }`}
                >
                  {chapter.priority}
                </span>
                <span className="chapter-expand">＋</span>
              </summary>
              <div className="chapter-body">
                <p>重要考点</p>
                <ul>
                  {chapter.points.map((point) => (
                    <li key={point}>{point}</li>
                  ))}
                </ul>
                <div className="chapter-action">
                  <span>
                    建议 {profile.minutes} 分钟｜{profile.mode}｜关联主体：{profile.entities}｜完成后按1·3·7天复习
                  </span>
                </div>
              </div>
            </details>
            );
          })}
        </div>

        <p className="chapter-note">
          章节结构按中级经济师现行考试体系整理；请用你手中的2026最新版教材目录核对当年微调内容。
        </p>
      </section>

      <section className="roadmap-section" id="roadmap">
        <div className="section-intro light">
          <span className="section-number">03</span>
          <div>
            <p className="section-kicker">{adaptivePlan.totalDays}天动态路线图</p>
            <h2>从Day 1到Day {adaptivePlan.totalDays}，阶段随考试日自动调整</h2>
          </div>
          <p>计划从{planStart}起算；周一至周四标准负荷、周五减量、周六日加量，所有规则均在本机离线计算。</p>
        </div>

        <div className="plan-toolbar">
          <div role="group" aria-label="筛选计划">
            <button
              className={planFilter === "all" ? "active" : ""}
              onClick={() => setPlanFilter("all")}
            >
              两科
            </button>
            <button
              className={planFilter === "basis" ? "active" : ""}
              onClick={() => setPlanFilter("basis")}
            >
              经济基础
            </button>
            <button
              className={planFilter === "building" ? "active" : ""}
              onClick={() => setPlanFilter("building")}
            >
              建筑与房地产
            </button>
          </div>
          <span>
            当前：第 {planWeek} 周 · {adaptivePlan.phase}
          </span>
        </div>

        <div className="week-list">
          {weeklyPlan.map((item) => (
            <details
              className={`week-row ${item.week === currentWeek ? "current" : ""}`}
              key={item.week}
              open={item.week === currentWeek}
            >
              <summary>
                <span className="week-badge">W{pad(item.week)}</span>
                <span className="week-date">内容批次 W{pad(item.week)} · 动态映射</span>
                <span className="week-phase">{item.phase}</span>
                <strong>
                  {planFilter === "basis"
                    ? item.basis
                    : planFilter === "building"
                      ? item.building
                      : item.target}
                </strong>
                <span className="expand-icon">＋</span>
              </summary>
              <div className="week-details">
                {(planFilter === "all" || planFilter === "basis") && (
                  <div>
                    <span className="subject-dot basis" />
                    <small>经济基础</small>
                    <strong>{item.basis}</strong>
                  </div>
                )}
                {(planFilter === "all" || planFilter === "building") && (
                  <div>
                    <span className="subject-dot building" />
                    <small>建筑与房地产</small>
                    <strong>{item.building}</strong>
                  </div>
                )}
                <div className="week-goal">
                  <small>本周验收</small>
                  <strong>{item.target}</strong>
                </div>
              </div>
            </details>
          ))}
        </div>
      </section>

      <section className="record-section" id="record">
        <div className="section-intro">
          <span className="section-number">04</span>
          <div>
            <p className="section-kicker">学习记录</p>
            <h2>记录结果，不记录自责</h2>
          </div>
          <p>所有数据仅保存在当前浏览器。每次学习结束，用半分钟留下真实记录。</p>
        </div>

        <div className="record-grid">
          <article className="form-card">
            <div className="form-card-heading">
              <span>＋</span>
              <div>
                <small>QUICK LOG</small>
                <h3>记一次学习</h3>
              </div>
            </div>
            <form onSubmit={addLog}>
              <label>
                科目
                <select
                  value={logSubject}
                  onChange={(event) =>
                    setLogSubject(event.target.value as SubjectKey)
                  }
                >
                  <option value="basis">经济基础知识</option>
                  <option value="building">建筑与房地产经济</option>
                </select>
              </label>
              <div className="form-row">
                <label>
                  学习分钟
                  <input
                    type="number"
                    min="1"
                    max="600"
                    value={logMinutes}
                    onChange={(event) =>
                      setLogMinutes(Number(event.target.value))
                    }
                  />
                </label>
                <label>
                  完成题数
                  <input
                    type="number"
                    min="0"
                    max="500"
                    value={logQuestions}
                    onChange={(event) =>
                      setLogQuestions(Number(event.target.value))
                    }
                  />
                </label>
                <label>
                  正确率 %
                  <input
                    type="number"
                    min="0"
                    max="100"
                    value={logAccuracy}
                    onChange={(event) =>
                      setLogAccuracy(Number(event.target.value))
                    }
                  />
                </label>
              </div>
              <button type="submit" className="primary-button">
                保存今日记录
              </button>
            </form>
          </article>

          <article className="log-card">
            <div className="log-heading">
              <div>
                <small>RECENT</small>
                <h3>最近学习</h3>
              </div>
              <span>{logs.length} 条</span>
            </div>
            {logs.length ? (
              <ul className="recent-list">
                {logs.slice(0, 5).map((log) => (
                  <li key={log.id}>
                    <span className={`log-mark ${log.subject}`}>
                      {log.subject === "basis" ? "基" : "专"}
                    </span>
                    <div>
                      <strong>{subjectMeta[log.subject].short}</strong>
                      <small>
                        {log.date.replaceAll("-", ".")} · {log.questions}题 ·
                        正确率{log.accuracy}%
                      </small>
                    </div>
                    <span>{formatMinutes(log.minutes)}</span>
                    <button
                      onClick={() =>
                        setLogs((items) =>
                          items.filter((item) => item.id !== log.id),
                        )
                      }
                      aria-label="删除这条学习记录"
                    >
                      ×
                    </button>
                  </li>
                ))}
              </ul>
            ) : (
              <div className="empty-state">
                <span>01</span>
                <p>第一次学习结束后，从这里开始积累。真实的1小时，比计划里的10小时更有力量。</p>
              </div>
            )}
          </article>

          <article className="weak-card">
            <div className="log-heading">
              <div>
                <small>REVIEW QUEUE</small>
                <h3>错题回炉</h3>
              </div>
              <span>{notes.filter((note) => !note.reviewed).length} 待复习</span>
            </div>
            <form onSubmit={addNote} className="note-form">
              <select
                value={noteSubject}
                aria-label="错题所属科目"
                onChange={(event) =>
                  setNoteSubject(event.target.value as SubjectKey)
                }
              >
                <option value="basis">经济基础</option>
                <option value="building">专业课</option>
              </select>
              <input
                value={noteText}
                onChange={(event) => setNoteText(event.target.value)}
                placeholder="记错因，例如：需求价格弹性方向判断"
                aria-label="错题或薄弱点"
              />
              <button type="submit">加入</button>
            </form>
            {notes.length ? (
              <ul className="note-list">
                {notes.slice(0, 5).map((note) => (
                  <li className={note.reviewed ? "reviewed" : ""} key={note.id}>
                    <button
                      className="review-check"
                      onClick={() =>
                        setNotes((items) =>
                          items.map((item) =>
                            item.id === note.id
                              ? { ...item, reviewed: !item.reviewed }
                              : item,
                          ),
                        )
                      }
                      aria-label={
                        note.reviewed ? "标记为待复习" : "标记为已复习"
                      }
                    >
                      ✓
                    </button>
                    <span className={`subject-dot ${note.subject}`} />
                    <p>{note.text}</p>
                    <button
                      className="note-delete"
                      onClick={() =>
                        setNotes((items) =>
                          items.filter((item) => item.id !== note.id),
                        )
                      }
                      aria-label="删除这条错题记录"
                    >
                      ×
                    </button>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="note-tip">
                建议只记“为什么错”，不要大段抄题。第1、3、7天各复习一次。
              </p>
            )}
          </article>
        </div>
      </section>

      <section className="method-section">
        <div>
          <span className="section-number">05</span>
          <p className="section-kicker">每章闭环</p>
          <h2>六步走完，才算学完</h2>
        </div>
        <ol>
          <li>
            <span>01</span>
            <strong>预习目录</strong>
            <small>10分钟</small>
          </li>
          <li>
            <span>02</span>
            <strong>听课精读</strong>
            <small>60—90分钟</small>
          </li>
          <li>
            <span>03</span>
            <strong>章节刷题</strong>
            <small>20—40题</small>
          </li>
          <li>
            <span>04</span>
            <strong>记录错因</strong>
            <small>不抄原题</small>
          </li>
          <li>
            <span>05</span>
            <strong>1·3·7复习</strong>
            <small>间隔记忆</small>
          </li>
          <li>
            <span>06</span>
            <strong>正确率验收</strong>
            <small>低于70%重做</small>
          </li>
        </ol>
      </section>

      <footer>
        <div className="footer-message">
          <span>稳</span>
          <div>
            <strong>今天做完，就已经在靠近上岸。</strong>
            <small>数据保存在本机浏览器，请勿清除站点数据。</small>
          </div>
        </div>
        <button onClick={() => scrollToSection("today")}>回到今日 ↑</button>
      </footer>
    </main>
  );
}
