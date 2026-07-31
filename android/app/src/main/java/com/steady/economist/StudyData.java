package com.steady.economist;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class StudyData {
    public static final LocalDate STUDY_START = LocalDate.of(2026, 8, 1);
    public static final LocalDate STUDY_END = LocalDate.of(2026, 11, 14);
    public static final int TOTAL_STUDY_DAYS = 106;
    public static final String BASIS = "basis";
    public static final String BUILDING = "building";

    private StudyData() {}

    public static final class Chapter {
        public final String subject;
        public final int number;
        public final String part;
        public final String title;
        public final String priority;
        public final List<String> points;

        Chapter(String subject, int number, String part, String title, String priority, String... points) {
            this.subject = subject;
            this.number = number;
            this.part = part;
            this.title = title;
            this.priority = priority;
            this.points = Collections.unmodifiableList(Arrays.asList(points));
        }
    }

    public static final class WeekPlan {
        public final int week;
        public final LocalDate start;
        public final LocalDate end;
        public final String days;
        public final String phase;
        public final String basis;
        public final String building;
        public final String target;

        WeekPlan(int week, String start, String end, String days, String phase,
                 String basis, String building, String target) {
            this.week = week;
            this.start = LocalDate.parse(start);
            this.end = LocalDate.parse(end);
            this.days = days;
            this.phase = phase;
            this.basis = basis;
            this.building = building;
            this.target = target;
        }
    }

    public static final class Task {
        public final String id;
        public final String subject;
        public final String title;
        public final String detail;
        public final int minutes;

        Task(String id, String subject, String title, String detail, int minutes) {
            this.id = id;
            this.subject = subject;
            this.title = title;
            this.detail = detail;
            this.minutes = minutes;
        }
    }

    private static Chapter c(String subject, int number, String part, String title,
                             String priority, String... points) {
        return new Chapter(subject, number, part, title, priority, points);
    }

    public static final List<Chapter> CHAPTERS = Collections.unmodifiableList(Arrays.asList(
        c(BASIS, 1, "经济学基础", "社会主义基本经济制度", "重点", "所有制、收入分配与社会主义市场经济体制", "公有制主体地位和国有经济主导作用", "按劳分配、要素分配与共同富裕"),
        c(BASIS, 2, "经济学基础", "市场需求、供给与均衡价格", "高频", "需求供给变动与曲线移动", "均衡价格、最高限价和保护价格", "价格、收入、交叉弹性的计算与应用"),
        c(BASIS, 3, "经济学基础", "生产和成本理论", "高频", "生产函数与边际报酬递减", "固定、可变和各类短期成本曲线", "利润最大化：边际收益等于边际成本"),
        c(BASIS, 4, "经济学基础", "市场结构理论", "高频", "四类市场结构特征", "不同市场的需求曲线和产量决策", "价格歧视、寡头模型与定价"),
        c(BASIS, 5, "经济学基础", "生产要素市场理论", "重点", "生产要素的派生需求", "边际收益产品与边际要素成本", "劳动、土地和资本供给曲线"),
        c(BASIS, 6, "经济学基础", "市场失灵和政府干预", "高频", "垄断、外部性、公共物品与信息不对称", "帕累托最优与资源配置", "税收、补贴、产权和管制的适用场景"),
        c(BASIS, 7, "经济学基础", "国民收入核算和简单宏观经济模型", "高频", "GDP三种核算方法与恒等式", "消费、储蓄和投资函数", "投资乘数与均衡收入计算"),
        c(BASIS, 8, "经济学基础", "经济增长和经济发展理论", "重点", "增长因素分解与全要素生产率", "经济周期类型和阶段", "经济发展、可持续发展与新发展理念"),
        c(BASIS, 9, "经济学基础", "价格总水平和就业、失业", "高频", "价格总水平指标及变动效应", "通货膨胀类型、成因与治理", "失业统计、奥肯定律和菲利普斯曲线"),
        c(BASIS, 10, "经济学基础", "国际贸易理论和政策", "重点", "绝对优势、比较优势和要素禀赋", "关税与非关税壁垒", "倾销、反倾销与世贸组织原则"),
        c(BASIS, 11, "财政", "公共物品与财政职能", "高频", "公共物品两大特征", "市场与政府的活动范围", "资源配置、收入分配和经济稳定职能"),
        c(BASIS, 12, "财政", "财政支出", "高频", "支出规模、结构和增长理论", "购买性与转移性支出的影响", "财政支出绩效评价"),
        c(BASIS, 13, "财政", "财政收入", "高频", "财政收入形式", "税负转嫁方式及影响因素", "国债功能、负担与限度"),
        c(BASIS, 14, "财政", "税收制度", "高频", "税制要素与税收分类", "增值税、消费税和所得税", "财产税和税收优惠易混点"),
        c(BASIS, 15, "财政", "政府预算", "重点", "政府预算职能、原则与分类", "我国政府预算体系", "预算编制、审查、执行和决算"),
        c(BASIS, 16, "财政", "财政管理体制", "重点", "财政体制内容与分税制", "事权、支出责任和收入划分", "转移支付类型与特点"),
        c(BASIS, 17, "财政", "财政政策", "高频", "财政政策目标、工具与传导", "扩张、紧缩和中性政策", "自动稳定器、乘数及时滞"),
        c(BASIS, 18, "货币与金融", "货币供求与货币均衡", "高频", "货币需求理论", "货币层次与信用创造", "货币均衡、通胀成因和治理"),
        c(BASIS, 19, "货币与金融", "中央银行与货币政策", "高频", "中央银行职能和业务", "准备金、再贴现和公开市场操作", "政策目标、中介目标与传导"),
        c(BASIS, 20, "货币与金融", "商业银行与金融市场", "高频", "商业银行业务与经营原则", "金融市场结构与工具", "利率、债券定价和市场效率"),
        c(BASIS, 21, "货币与金融", "金融风险与金融监管", "高频", "信用、市场、流动性和操作风险", "金融危机类型与传染", "巴塞尔协议与我国监管体系"),
        c(BASIS, 22, "货币与金融", "对外金融关系与政策", "高频", "汇率制度及变动影响", "国际收支平衡表", "国际储备与国际货币体系"),
        c(BASIS, 23, "统计", "统计与统计数据", "重点", "总体、样本、参数和统计量", "数据类型的区分", "调查方式与数据质量"),
        c(BASIS, 24, "统计", "描述统计", "高频", "均值、中位数和众数", "方差、标准差和离散系数", "偏态系数与相关系数"),
        c(BASIS, 25, "统计", "抽样调查", "高频", "概率与非概率抽样", "五种概率抽样方法", "抽样误差和样本量影响因素"),
        c(BASIS, 26, "统计", "回归分析", "高频", "相关与因果的区别", "一元线性回归和最小二乘法", "决定系数与回归预测"),
        c(BASIS, 27, "统计", "时间序列分析", "高频", "水平和速度分析指标", "平均发展速度计算", "移动平均和季节因素"),
        c(BASIS, 28, "会计", "会计概论", "高频", "会计职能、目标和使用者", "基本假设、基础和质量要求", "会计要素、计量属性与等式"),
        c(BASIS, 29, "会计", "会计循环", "重点", "账户结构与借贷记账法", "凭证、账簿和试算平衡", "期末调整与结账"),
        c(BASIS, 30, "会计", "会计报表", "高频", "资产负债表项目与排列", "利润表结构与利润层次", "现金流分类与报表勾稽"),
        c(BASIS, 31, "会计", "财务报表分析", "核心计算", "流动、速动比率和资产负债率", "周转率与周转天数", "盈利指标和杜邦分析"),
        c(BASIS, 32, "会计", "政府会计", "重点", "预算会计与财务会计双功能", "政府会计要素", "决算报告与财务报告区别"),
        c(BASIS, 33, "法律", "法律对经济关系的调整", "重点", "调整经济关系的法律体系", "民商法和经济法的作用", "法律关系主体、客体与内容"),
        c(BASIS, 34, "法律", "物权法律制度", "高频", "物权法定与公示公信", "所有权、用益物权和担保物权", "登记、交付和善意取得"),
        c(BASIS, 35, "法律", "合同法律制度", "高频", "合同订立、效力、履行和保全", "保证、抵押、质押、留置和定金", "合同终止与违约责任"),
        c(BASIS, 36, "法律", "公司法律制度", "高频", "两类公司设立", "股东权利、组织机构和董监高责任", "股权转让、重组与清算"),
        c(BASIS, 37, "法律", "其他法律制度", "重点", "专利权和商标权", "劳动合同解除和经济补偿", "消费者、产品质量和反垄断制度"),
        c(BUILDING, 1, "市场与投资", "建筑与房地产市场", "高频", "市场运行机制与主体", "房地产供需、价格与周期", "建设实施和承发包模式"),
        c(BUILDING, 2, "市场与投资", "投资项目经济分析与评价方法", "核心计算", "资金时间价值与等值计算", "净现值、内部收益率和回收期", "盈亏平衡、敏感性和风险分析"),
        c(BUILDING, 3, "市场与投资", "项目策划与可行性研究", "高频", "项目策划与房地产开发流程", "可行性研究内容和市场分析", "财务评价与方案比选"),
        c(BUILDING, 4, "工程管理", "建设工程造价构成及计价", "核心计算", "设备、建安和工程建设其他费", "预备费、建设期利息和价差", "工程量清单、合同价款与结算"),
        c(BUILDING, 5, "工程管理", "工程网络计划技术", "核心计算", "双代号与单代号网络图", "六个时间参数和时差", "关键线路与工期费用优化"),
        c(BUILDING, 6, "工程管理", "建设工程招投标", "高频", "必须招标范围与招标方式", "招标到定标的完整程序", "联合体、否决投标与异议投诉"),
        c(BUILDING, 7, "工程管理", "建设工程合同管理", "高频", "各类建设合同核心条款", "工期、质量、价款、变更和索赔", "风险分担与争议解决"),
        c(BUILDING, 8, "工程管理", "建设工程监理", "重点", "监理制度、范围与责任", "监理规划、细则和工作程序", "质量、进度、造价和安全管理"),
        c(BUILDING, 9, "工程管理", "建设工程风险管理与保险", "重点", "风险识别、评价和应对", "回避、减轻、转移和自留", "工程一切险及责任保险"),
        c(BUILDING, 10, "现代建造", "建筑信息模型（BIM）与建筑智能化", "重点", "BIM特征、标准与模型信息", "设计施工运维阶段应用", "智能建筑与信息技术融合"),
        c(BUILDING, 11, "现代建造", "绿色建筑", "重点", "绿色建筑理念与政策", "五类评价指标", "评价等级与全寿命期管理"),
        c(BUILDING, 12, "现代建造", "装配式建筑", "重点", "混凝土、钢和木结构体系", "标准化设计和装配化施工", "装配率、质量控制与效益" )
    ));

    private static WeekPlan w(int week, String start, String end, String days, String phase,
                              String basis, String building, String target) {
        return new WeekPlan(week, start, end, days, phase, basis, building, target);
    }

    public static final List<WeekPlan> WEEKS = Collections.unmodifiableList(Arrays.asList(
        w(1, "2026-08-01", "2026-08-09", "Day 1—9", "系统学习", "第1—5章：制度、供需、成本、市场结构、要素市场", "第1—2章：市场运行＋投资评价", "完成开篇7章，弹性、成本曲线和资金时间价值正确率≥65%"),
        w(2, "2026-08-10", "2026-08-16", "Day 10—16", "系统学习", "第6—10章：市场失灵、宏观模型、增长、价格就业、国际贸易", "第3章：策划与可行性研究", "掌握GDP、乘数、通胀和可研评价框架"),
        w(3, "2026-08-17", "2026-08-23", "Day 17—23", "系统学习", "第11—15章：财政职能、支出、收入、税制、预算", "第4章：工程造价与计价", "税制与造价构成做成对比表，完成计算周测"),
        w(4, "2026-08-24", "2026-08-30", "Day 24—30", "系统学习", "第16—20章：财政体制、政策、货币供求、央行、商业银行", "第5—6章：网络计划＋招投标", "会算时差、会判关键线路，政策工具不混淆"),
        w(5, "2026-08-31", "2026-09-06", "Day 31—37", "系统学习", "第21—25章：金融风险、对外金融、统计、描述统计、抽样", "第7—8章：合同＋监理", "完成统计公式表与合同程序时间轴"),
        w(6, "2026-09-07", "2026-09-13", "Day 38—44", "系统学习", "第26—31章：回归、时间序列、会计与财务分析", "第9—10章：风险保险＋BIM", "突破回归、时间序列和财务指标计算"),
        w(7, "2026-09-14", "2026-09-20", "Day 45—51", "系统学习", "第32—37章：政府会计＋法律", "第11—12章：绿色＋装配式", "49章第一轮全部结束"),
        w(8, "2026-09-21", "2026-09-27", "Day 52—58", "强化巩固", "第1—10章经济学专题", "第2—3章投资评价案例", "高频计算二刷，专题正确率达到75%"),
        w(9, "2026-09-28", "2026-10-04", "Day 59—65", "强化巩固", "第11—22章财政金融专题", "第4—5章造价＋网络计划", "熟练识别政策工具和公式场景"),
        w(10, "2026-10-05", "2026-10-11", "Day 66—72", "强化巩固", "第23—32章统计会计专题", "第6—9章招投标、合同、监理、风险", "计算和程序题正确率达到80%"),
        w(11, "2026-10-12", "2026-10-18", "Day 73—79", "强化巩固", "第33—37章法律专题", "第1、10—12章市场与现代建造", "第二轮结束，两科各完成1套综合卷"),
        w(12, "2026-10-19", "2026-10-25", "Day 80—86", "真题模考", "近年真题2套＋错因统计", "近年真题2套＋案例拆解", "严格限时，每套卷用同等时间复盘"),
        w(13, "2026-10-26", "2026-11-01", "Day 87—93", "真题模考", "真题/模拟3套＋机考节奏", "真题/模拟3套＋计算速度", "两科稳定90+，形成多选题策略"),
        w(14, "2026-11-02", "2026-11-08", "Day 94—100", "冲刺", "错题＋高频数字、主体、期限", "公式＋程序节点＋案例易错点", "完成2次双科连考，成绩稳定100左右"),
        w(15, "2026-11-09", "2026-11-14", "Day 101—106", "冲刺", "错题、对比表和高频考点", "公式、流程和典型案例", "11月14日停止高强度刷题，稳定迎考")
    ));

    public static int studyDay(LocalDate date) {
        if (date.isBefore(STUDY_START)) return 0;
        if (date.isAfter(STUDY_END)) return TOTAL_STUDY_DAYS;
        return (int) ChronoUnit.DAYS.between(STUDY_START, date) + 1;
    }

    public static WeekPlan currentWeek(LocalDate date) {
        for (WeekPlan week : WEEKS) {
            if (!date.isBefore(week.start) && !date.isAfter(week.end)) return week;
        }
        return date.isBefore(STUDY_START) ? WEEKS.get(0) : WEEKS.get(WEEKS.size() - 1);
    }

    public static List<Task> tasksFor(LocalDate date) {
        List<Task> tasks = new ArrayList<>();
        WeekPlan week = currentWeek(date);
        if (date.isBefore(STUDY_START)) {
            tasks.add(new Task("launch-outline", BASIS, "浏览两科教材目录", "标记熟悉、陌生和计算类章节", 35));
            tasks.add(new Task("launch-test", BUILDING, "完成一次摸底小测", "不用在意分数，只定位薄弱点", 45));
            tasks.add(new Task("launch-system", BASIS, "准备错题与公式记录", "只记错因、公式场景和易混项", 25));
            return tasks;
        }
        if (date.equals(STUDY_START)) {
            tasks.add(new Task("day1-basis-1", BASIS, "第1章 社会主义基本经济制度", "精读框架＋章节题20道", 75));
            tasks.add(new Task("day1-basis-2", BASIS, "第2章 供需与均衡价格（上）", "掌握曲线移动与均衡价格", 70));
            tasks.add(new Task("day1-building-1", BUILDING, "专业第1章 建筑与房地产市场（上）", "梳理市场主体、运行机制与实施模式", 55));
            return tasks;
        }
        int weekday = date.getDayOfWeek().getValue();
        String prefix = "w" + week.week + "-d" + studyDay(date);
        switch (weekday) {
            case 1:
                tasks.add(new Task(prefix + "-basis", BASIS, week.basis, "新课60分钟＋章节题20道", 100));
                tasks.add(new Task(prefix + "-review", BUILDING, "复习专业课错题", "只看错因，再做一遍", 20));
                break;
            case 2:
                tasks.add(new Task(prefix + "-building", BUILDING, week.building, "新课60分钟＋章节题20道", 100));
                tasks.add(new Task(prefix + "-recall", BASIS, "经济基础3日回顾", "闭书复述框架和关键词", 20));
                break;
            case 3:
                tasks.add(new Task(prefix + "-basis", BASIS, week.basis, "继续新课＋易混点对比", 90));
                tasks.add(new Task(prefix + "-memory", BASIS, "高频考点滚动背诵", "数字、主体、条件各过一遍", 25));
                break;
            case 4:
                tasks.add(new Task(prefix + "-building", BUILDING, week.building, "继续新课＋计算题专项", 90));
                tasks.add(new Task(prefix + "-formula", BUILDING, "公式场景辨析", "说清何时用、单位是什么", 25));
                break;
            case 5:
                tasks.add(new Task(prefix + "-errors", BASIS, "本周错题重做", "两科各20分钟", 40));
                tasks.add(new Task(prefix + "-review", BUILDING, "完成本周知识回顾", week.target, 45));
                break;
            case 6:
                tasks.add(new Task(prefix + "-basis", BASIS, "经济基础深度学习", week.basis, 120));
                tasks.add(new Task(prefix + "-building", BUILDING, "专业课巩固", week.building, 60));
                break;
            default:
                tasks.add(new Task(prefix + "-building", BUILDING, "专业课深度学习", week.building, 120));
                tasks.add(new Task(prefix + "-plan", BASIS, "经济基础回顾＋下周计划", week.target, 90));
        }
        return tasks;
    }

    public static void validate() {
        long basis = CHAPTERS.stream().filter(chapter -> BASIS.equals(chapter.subject)).count();
        long building = CHAPTERS.stream().filter(chapter -> BUILDING.equals(chapter.subject)).count();
        if (basis != 37 || building != 12 || WEEKS.size() != 15) {
            throw new IllegalStateException("Study catalog is incomplete");
        }
        if (ChronoUnit.DAYS.between(STUDY_START, STUDY_END) + 1 != TOTAL_STUDY_DAYS) {
            throw new IllegalStateException("Study day range is inconsistent");
        }
    }
}
