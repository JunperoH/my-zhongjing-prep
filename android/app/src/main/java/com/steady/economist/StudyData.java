package com.steady.economist;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class StudyData {
    public static final LocalDate STUDY_START = LocalDate.of(2026, 8, 1);
    public static final LocalDate STUDY_END = LocalDate.of(2026, 11, 14);
    public static final int TOTAL_STUDY_DAYS = 106;
    public static final int MIN_PLAN_DAYS = 75;
    public static final int MIN_CRAM_DAYS = 21;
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
        public final int minutes;
        public final String mode;
        public final String entities;

        Chapter(String subject, int number, String part, String title, String priority, String... points) {
            this.subject = subject;
            this.number = number;
            this.part = part;
            this.title = title;
            this.priority = priority;
            this.points = Collections.unmodifiableList(Arrays.asList(points));
            this.minutes = chapterMinutes(subject, number, priority);
            this.mode = studyMode(part, priority);
            this.entities = relatedEntities(part);
        }
    }

    private static final class ChapterState {
        final Chapter chapter;
        int assigned;
        int segment;

        ChapterState(Chapter chapter) {
            this.chapter = chapter;
        }
    }

    private static final class CompletedChapter {
        final Chapter chapter;
        final int day;

        CompletedChapter(Chapter chapter, int day) {
            this.chapter = chapter;
            this.day = day;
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

    public static final class AdaptivePlan {
        public final int totalDays;
        public final int studyDay;
        public final String phase;
        public final int phaseIndex;
        public final int phaseDay;
        public final int[] phaseDays;
        public final int referenceWeek;
        public final boolean cram;
        public final boolean tooLate;
        public final List<Task> tasks;

        AdaptivePlan(int totalDays, int studyDay, String phase, int phaseIndex, int phaseDay,
                     int[] phaseDays, int referenceWeek, boolean cram, boolean tooLate,
                     List<Task> tasks) {
            this.totalDays = totalDays;
            this.studyDay = studyDay;
            this.phase = phase;
            this.phaseIndex = phaseIndex;
            this.phaseDay = phaseDay;
            this.phaseDays = phaseDays;
            this.referenceWeek = referenceWeek;
            this.cram = cram;
            this.tooLate = tooLate;
            this.tasks = Collections.unmodifiableList(tasks);
        }

        public String phaseSummary() {
            if (tooLate) return "少于" + MIN_CRAM_DAYS + "天  连应急计划都来不及了\n建议调整考试日期；若仍参加，只看临考抢救清单";
            if (cram) return "少于" + MIN_PLAN_DAYS + "天  还是抱佛脚吧\n高频考点＋公式＋近年真题优先";
            int firstEnd = phaseDays[0];
            int reinforcementEnd = firstEnd + phaseDays[1];
            int mockEnd = reinforcementEnd + phaseDays[2];
            return "Day 1—" + firstEnd + "  学完49章\n"
                + "Day " + (firstEnd + 1) + "—" + reinforcementEnd + "  专题强化\n"
                + "Day " + (reinforcementEnd + 1) + "—" + mockEnd + "  真题模考\n"
                + "Day " + (mockEnd + 1) + "—" + totalDays + "  考前冲刺";
        }
    }

    private static Chapter c(String subject, int number, String part, String title,
                             String priority, String... points) {
        return new Chapter(subject, number, part, title, priority, points);
    }

    private static String chapterKey(String subject, int number) {
        return subject + "-" + number;
    }

    private static String chapterKey(Chapter chapter) {
        return chapterKey(chapter.subject, chapter.number);
    }

    private static int chapterMinutes(String subject, int number, String priority) {
        switch (chapterKey(subject, number)) {
            case "basis-2": return 120;
            case "basis-3": return 105;
            case "basis-7": return 120;
            case "basis-14": return 120;
            case "basis-18": return 105;
            case "basis-20": return 105;
            case "basis-24": return 105;
            case "basis-25": return 105;
            case "basis-26": return 105;
            case "basis-27": return 120;
            case "basis-29": return 105;
            case "basis-31": return 135;
            case "basis-34": return 105;
            case "basis-35": return 120;
            case "basis-36": return 105;
            case "basis-37": return 105;
            case "building-1": return 105;
            case "building-2": return 180;
            case "building-3": return 120;
            case "building-4": return 180;
            case "building-5": return 180;
            case "building-6": return 135;
            case "building-7": return 135;
            case "building-8": return 105;
            case "building-9": return 105;
            case "building-10": return 105;
            case "building-11": return 90;
            case "building-12": return 105;
            default:
                int base = "核心计算".equals(priority) ? 150 : "高频".equals(priority) ? 90 : 75;
                return base + (BUILDING.equals(subject) ? 15 : 0);
        }
    }

    private static String studyMode(String part, String priority) {
        if ("核心计算".equals(priority)) return "公式推导＋计算训练＋场景判断";
        switch (part) {
            case "经济学基础": return "理解＋图形＋计算";
            case "财政": return "制度对比＋主体程序";
            case "货币与金融": return "工具辨析＋传导链条";
            case "统计": return "公式理解＋指标辨析";
            case "会计": return "规则理解＋报表计算";
            case "法律": return "权利义务＋主体程序";
            case "市场与投资": return "案例理解＋投资计算";
            case "工程管理": return "主体程序＋计算案例";
            default: return "框架指标＋场景应用";
        }
    }

    private static String relatedEntities(String part) {
        switch (part) {
            case "经济学基础": return "消费者、生产者与政府";
            case "财政": return "财政部门、税务机关与各级政府";
            case "货币与金融": return "中央银行、商业银行与监管机构";
            case "统计": return "调查者、总体、样本与数据使用者";
            case "会计": return "会计主体、管理者与报表使用者";
            case "法律": return "权利人、合同当事人与公司主体";
            case "市场与投资": return "投资人、建设单位与市场参与方";
            case "工程管理": return "建设、施工、监理与招投标主体";
            default: return "建设、设计、施工与运维主体";
        }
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

    private static final int[][] FIRST_PASS_DAY_RANGES = {
        {1, 9}, {10, 16}, {17, 23}, {24, 30}, {31, 37}, {38, 44}, {45, 51}
    };

    private static final List<List<String>> FIRST_PASS_BATCHES = Arrays.asList(
        Arrays.asList("basis-1", "basis-2", "building-1", "basis-3", "building-2", "basis-4", "basis-5"),
        Arrays.asList("basis-6", "basis-7", "building-3", "basis-8", "basis-9", "basis-10"),
        Arrays.asList("basis-11", "basis-12", "building-4", "basis-13", "basis-14", "basis-15"),
        Arrays.asList("basis-16", "building-5", "basis-17", "basis-18", "building-6", "basis-19", "basis-20"),
        Arrays.asList("basis-21", "building-7", "basis-22", "basis-23", "building-8", "basis-24", "basis-25"),
        Arrays.asList("basis-26", "building-9", "basis-27", "basis-28", "building-10", "basis-29", "basis-30", "basis-31"),
        Arrays.asList("basis-32", "building-11", "basis-33", "basis-34", "building-12", "basis-35", "basis-36", "basis-37")
    );

    private static Chapter findChapter(String key) {
        for (Chapter chapter : CHAPTERS) {
            if (chapterKey(chapter).equals(key)) return chapter;
        }
        throw new IllegalStateException("缺少章节：" + key);
    }

    private static String chapterLabel(Chapter chapter) {
        return (BASIS.equals(chapter.subject) ? "经济基础" : "专业") + "第" + chapter.number + "章";
    }

    private static int baseCapacityForDate(LocalDate date) {
        int weekday = date.getDayOfWeek().getValue() % 7;
        if (weekday == 0 || weekday == 6) return 210;
        if (weekday == 5) return 90;
        return 120;
    }

    private static int capacityForStudyDay(int studyDay) {
        return baseCapacityForDate(STUDY_START.plusDays(studyDay - 1L));
    }

    private static int[][] scaledBatchRanges(int firstPassDays) {
        int[][] ranges = new int[FIRST_PASS_DAY_RANGES.length][2];
        int previousEnd = 0;
        for (int index = 0; index < FIRST_PASS_DAY_RANGES.length; index++) {
            int remainingBatches = FIRST_PASS_DAY_RANGES.length - index - 1;
            int proportionalEnd = Math.round(FIRST_PASS_DAY_RANGES[index][1] * firstPassDays / 51f);
            int end = index == FIRST_PASS_DAY_RANGES.length - 1
                ? firstPassDays
                : Math.max(previousEnd + 1, Math.min(firstPassDays - remainingBatches, proportionalEnd));
            ranges[index][0] = previousEnd + 1;
            ranges[index][1] = end;
            previousEnd = end;
        }
        return ranges;
    }

    private static int batchIndexForDay(int studyDay, int[][] ranges) {
        for (int index = 0; index < ranges.length; index++) {
            if (studyDay >= ranges[index][0] && studyDay <= ranges[index][1]) {
                return index;
            }
        }
        throw new IllegalArgumentException("第一轮日期超出范围：" + studyDay);
    }

    private static Map<Integer, List<Task>> buildFirstPassSchedule() {
        return buildFirstPassSchedule(STUDY_START, 51, "106");
    }

    private static Map<Integer, List<Task>> buildFirstPassSchedule(
        LocalDate planStart, int firstPassDays, String signature
    ) {
        List<List<String>> scheduleBatches;
        int[][] batchRanges;
        if (firstPassDays < 51) {
            List<String> allChapters = new ArrayList<>();
            for (List<String> batch : FIRST_PASS_BATCHES) allChapters.addAll(batch);
            scheduleBatches = Collections.singletonList(allChapters);
            batchRanges = new int[][] {{1, firstPassDays}};
        } else {
            scheduleBatches = FIRST_PASS_BATCHES;
            batchRanges = scaledBatchRanges(firstPassDays);
        }
        List<List<ChapterState>> batchStates = new ArrayList<>();
        for (List<String> batch : scheduleBatches) {
            List<ChapterState> states = new ArrayList<>();
            for (String key : batch) states.add(new ChapterState(findChapter(key)));
            batchStates.add(states);
        }

        Map<Integer, List<Task>> schedule = new HashMap<>();
        List<CompletedChapter> completed = new ArrayList<>();

        for (int day = 1; day <= firstPassDays; day++) {
            int batchIndex = batchIndexForDay(day, batchRanges);
            List<ChapterState> states = batchStates.get(batchIndex);
            int cursor = 0;
            while (cursor < states.size() && states.get(cursor).assigned == states.get(cursor).chapter.minutes) cursor++;
            List<CompletedChapter> due = new ArrayList<>();
            for (CompletedChapter item : completed) {
                int gap = day - item.day;
                if (gap == 1 || gap == 3 || gap == 7) due.add(item);
            }

            int reviewMinutes = due.isEmpty() ? 0 : 15;
            int batchMinutes = 0;
            for (ChapterState state : states) batchMinutes += state.chapter.minutes;
            int batchBaseCapacity = 0;
            for (int batchDay = batchRanges[batchIndex][0]; batchDay <= batchRanges[batchIndex][1]; batchDay++) {
                batchBaseCapacity += baseCapacityForDate(planStart.plusDays(batchDay - 1L));
            }
            int batchDayCount = batchRanges[batchIndex][1] - batchRanges[batchIndex][0] + 1;
            double intensity = firstPassDays >= 51 ? 1d : Math.max(1d,
                ((batchMinutes + batchDayCount * 20) * 1.12d) / batchBaseCapacity);
            int dayCapacity = (int) Math.ceil(
                baseCapacityForDate(planStart.plusDays(day - 1L)) * intensity / 5d) * 5;
            int remaining = dayCapacity - reviewMinutes;
            List<Task> tasks = new ArrayList<>();
            String anchorSubject = null;

            while (cursor < states.size() && remaining >= 25) {
                ChapterState state = states.get(cursor);
                Chapter chapter = state.chapter;
                int chapterRemaining = chapter.minutes - state.assigned;
                int minutes = Math.min(75, Math.min(chapterRemaining, remaining));
                int remainderAfter = chapterRemaining - minutes;
                if (remainderAfter > 0 && remainderAfter < 25) {
                    int adjusted = chapterRemaining - 25;
                    if (adjusted >= 25 && adjusted <= remaining) minutes = adjusted;
                    else break;
                }
                if (minutes < 25) break;

                int pointStart = state.assigned * chapter.points.size() / chapter.minutes;
                state.assigned += minutes;
                state.segment++;
                boolean completedNow = state.assigned == chapter.minutes;
                int pointEnd = Math.max(pointStart + 1,
                    (int) Math.ceil(state.assigned * chapter.points.size() / (double) chapter.minutes));
                String suffix;
                if (state.segment == 1 && completedNow) suffix = "";
                else if (state.segment == 1) suffix = "（上）";
                else if (completedNow) suffix = "（收尾）";
                else suffix = "（续）";
                tasks.add(new Task(
                    "p" + signature + "-d" + day + "-" + chapterKey(chapter) + "-u" + state.segment,
                    chapter.subject,
                    chapterLabel(chapter) + " " + chapter.title + suffix,
                    chapter.mode + "｜关联主体：" + chapter.entities + "｜"
                        + String.join("；", chapter.points.subList(pointStart, pointEnd)),
                    minutes
                ));
                anchorSubject = chapter.subject;
                remaining -= minutes;
                if (completedNow) {
                    completed.add(new CompletedChapter(chapter, day));
                    cursor++;
                }
            }

            if (!due.isEmpty()) {
                List<String> labels = new ArrayList<>();
                Set<String> subjects = new HashSet<>();
                for (CompletedChapter item : due) {
                    labels.add(chapterLabel(item.chapter));
                    subjects.add(item.chapter.subject);
                }
                String subject = subjects.size() == 1 ? due.get(0).chapter.subject : BASIS;
                tasks.add(new Task(
                    "p" + signature + "-d" + day + "-spaced-review",
                    subject,
                    "1·3·7 回顾：" + String.join("、", labels),
                    "闭书复述框架，再核对主体、条件、程序和公式场景",
                    reviewMinutes
                ));
            }

            if (remaining >= 20) {
                boolean unfinished = cursor < states.size();
                tasks.add(new Task(
                    "p" + signature + "-d" + day + "-practice",
                    anchorSubject == null ? BASIS : anchorSubject,
                    unfinished ? "当日章节题巩固" : "本周章节查漏补缺",
                    unfinished ? "完成对应章节题，记录错因而不是抄题" : "对照本周章节清单补齐薄弱点，未掌握内容进入错题回炉",
                    Math.min(remaining, 40)
                ));
            }

            schedule.put(day, Collections.unmodifiableList(tasks));
            if (day == batchRanges[batchIndex][1]) {
                for (ChapterState state : states) {
                    if (state.assigned != state.chapter.minutes) {
                        throw new IllegalStateException("第" + (batchIndex + 1) + "周章节未能按时完成："
                            + chapterLabel(state.chapter) + " " + state.assigned + "/" + state.chapter.minutes + "分钟");
                    }
                }
            }
        }

        if (completed.size() != CHAPTERS.size()) {
            throw new IllegalStateException("第一轮章节未能在 Day " + firstPassDays + " 前完成");
        }
        return Collections.unmodifiableMap(schedule);
    }

    private static final Map<Integer, List<Task>> FIRST_PASS_SCHEDULE = buildFirstPassSchedule();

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

    private static List<Task> reinforcementTasks(int day, int weekday, WeekPlan week) {
        List<Task> tasks = new ArrayList<>();
        String id = "d" + day;
        switch (weekday) {
            case 1:
                tasks.add(new Task(id + "-basis-topic", BASIS, week.basis, "按知识链重组考点，先闭书输出再做专题题", 90));
                tasks.add(new Task(id + "-building-recall", BUILDING, "专业课1·3·7回顾", "核对公式场景、单位和责任主体", 30));
                break;
            case 2:
                tasks.add(new Task(id + "-building-topic", BUILDING, week.building, "案例拆解＋计算或程序题专项", 90));
                tasks.add(new Task(id + "-basis-recall", BASIS, "经济基础易混点回顾", "主体、工具、条件和期限做对比", 30));
                break;
            case 3:
                tasks.add(new Task(id + "-basis-drill", BASIS, week.basis + "｜专题训练", "完成30道题并按概念、计算、审题归因", 90));
                tasks.add(new Task(id + "-basis-map", BASIS, "主体与部门关系图", "画出本专题涉及主体、职能、权利和传导关系", 30));
                break;
            case 4:
                tasks.add(new Task(id + "-building-case", BUILDING, week.building + "｜案例训练", "先判断主体和程序，再选择公式并计算", 90));
                tasks.add(new Task(id + "-formula", BUILDING, "公式与程序默写", "写明适用条件、单位、顺序和常见陷阱", 30));
                break;
            case 5:
                tasks.add(new Task(id + "-errors", BASIS, "双科错题重做", "遮住答案重做，只保留仍会犯错的题", 60));
                tasks.add(new Task(id + "-acceptance", BUILDING, "本周专题验收", week.target, 30));
                break;
            case 6:
                tasks.add(new Task(id + "-basis-deep", BASIS, week.basis + "｜综合训练", "限时训练、订正和知识链复述连续完成", 120));
                tasks.add(new Task(id + "-building-review", BUILDING, "专业课案例回炉", week.building, 60));
                break;
            default:
                tasks.add(new Task(id + "-building-deep", BUILDING, week.building + "｜深度训练", "计算、程序和案例完整走一遍", 120));
                tasks.add(new Task(id + "-weekly-review", BASIS, "周复盘与下周计划", week.target, 60));
        }
        return tasks;
    }

    private static List<Task> mockTasks(int day, int weekday, WeekPlan week) {
        List<Task> tasks = new ArrayList<>();
        String id = "d" + day;
        switch (weekday) {
            case 1:
                tasks.add(new Task(id + "-basis-mock", BASIS, "经济基础限时套卷", week.basis, 140));
                break;
            case 2:
                tasks.add(new Task(id + "-basis-review", BASIS, "经济基础整卷复盘", "统计知识漏洞、审题失误和时间分配", 90));
                tasks.add(new Task(id + "-building-warmup", BUILDING, "专业课公式热身", "公式场景、单位和计算器操作", 30));
                break;
            case 3:
                tasks.add(new Task(id + "-building-mock", BUILDING, "专业课限时套卷", week.building, 140));
                break;
            case 4:
                tasks.add(new Task(id + "-building-review", BUILDING, "专业课整卷复盘", "按主体、程序、公式和案例拆解错因", 90));
                tasks.add(new Task(id + "-basis-choice", BASIS, "经济基础多选题策略", "练习保守选择和不确定项取舍", 30));
                break;
            case 5:
                tasks.add(new Task(id + "-weakness", BASIS, "双科薄弱专题补洞", "只处理本周套卷暴露的前三个问题", 90));
                break;
            case 6:
                tasks.add(new Task(id + "-combined", BASIS, "双科连考或补充套卷", "模拟真实机考节奏，中途不查资料", 180));
                break;
            default:
                tasks.add(new Task(id + "-weekly-errors", BUILDING, "错题二次作答", "隔离答案重新作答并说明每个选项", 90));
                tasks.add(new Task(id + "-weekly-score", BASIS, "周成绩复盘", week.target, 45));
        }
        return tasks;
    }

    private static List<Task> sprintTasks(int day, int weekday, WeekPlan week) {
        List<Task> tasks = new ArrayList<>();
        String id = "d" + day;
        boolean primaryBuilding = weekday == 2 || weekday == 4 || weekday == 0;
        boolean weekend = weekday == 0 || weekday == 6;
        String primary = primaryBuilding ? BUILDING : BASIS;
        String topic = primaryBuilding ? week.building : week.basis;
        tasks.add(new Task(id + "-sprint-main", primary, topic,
            "只看高频清单、错题和已做过的典型题，不再扩展新资料", weekend ? 90 : 60));
        tasks.add(new Task(id + "-sprint-recall", primaryBuilding ? BASIS : BUILDING, "闭书轻量回顾",
            weekday == 6 ? week.target : "复述主体、期限、公式场景和易错边界", weekend ? 45 : 30));
        return tasks;
    }

    private static int[] allocatePhaseDays(int totalDays) {
        int firstPass = Math.round(totalDays * 51f / TOTAL_STUDY_DAYS);
        int reinforcement = Math.round(totalDays * 28f / TOTAL_STUDY_DAYS);
        int mock = Math.round(totalDays * 14f / TOTAL_STUDY_DAYS);
        return new int[] {firstPass, reinforcement, mock,
            totalDays - firstPass - reinforcement - mock};
    }

    private static List<Task> cramTasks(LocalDate date, String signature) {
        int weekday = date.getDayOfWeek().getValue() % 7;
        boolean weekend = weekday == 0 || weekday == 6;
        boolean friday = weekday == 5;
        boolean primaryBuilding = weekday == 0 || weekday == 2 || weekday == 4;
        String primary = primaryBuilding ? BUILDING : BASIS;
        String secondary = primaryBuilding ? BASIS : BUILDING;
        int mainMinutes = weekend ? 90 : friday ? 50 : 70;
        int reviewMinutes = weekend ? 75 : friday ? 30 : 45;
        String id = "cram-" + signature + "-" + date;
        List<Task> tasks = new ArrayList<>();
        tasks.add(new Task(id + "-main", primary,
            primaryBuilding ? "专业课高频计算与程序速攻" : "经济基础高频考点速攻",
            "只抓高频章节、必背主体期限和最常考公式，不再追求完整覆盖", mainMinutes));
        tasks.add(new Task(id + "-review", secondary, "真题错项与公式清单回炉",
            "先做近年真题，再按错因回看对应考点；不会的内容当天闭环", reviewMinutes));
        if (weekend) {
            tasks.add(new Task(id + "-mock", primary, "限时半套卷或案例串练",
                "用考试节奏训练取舍，完成后只复盘高价值错误", 45));
        }
        return tasks;
    }

    private static List<Task> lastResortTasks(LocalDate date, String signature) {
        String id = "last-resort-" + signature + "-" + date;
        return Arrays.asList(
            new Task(id + "-mock", BASIS, "先做一套近年真题，判断是否继续参考",
                "严格计时，只确认当前分数、题型和最明显短板；不再制定完整章节计划", 140),
            new Task(id + "-list", BUILDING, "只保留公式、主体期限与高频错项",
                "如果仍决定参加，只看能直接换分的清单；建议优先调整考试日期", 45)
        );
    }

    private static List<Task> prefixTasks(List<Task> source, String signature) {
        List<Task> tasks = new ArrayList<>();
        for (Task task : source) {
            tasks.add(new Task("p" + signature + "-" + task.id, task.subject,
                task.title, task.detail, task.minutes));
        }
        return tasks;
    }

    public static AdaptivePlan planFor(LocalDate today, LocalDate planStart, LocalDate examDate) {
        int totalDays = (int) Math.max(0, ChronoUnit.DAYS.between(planStart, examDate));
        int studyDay = today.isBefore(planStart)
            ? 0
            : Math.max(1, Math.min(Math.max(totalDays, 1),
                (int) ChronoUnit.DAYS.between(planStart, today) + 1));
        String signature = planStart + "-" + examDate;
        if (totalDays < MIN_CRAM_DAYS) {
            return new AdaptivePlan(totalDays, studyDay, "临考抢救", 5, studyDay,
                new int[] {0, 0, 0, 0}, 15, false, true,
                lastResortTasks(today, signature));
        }
        if (totalDays < MIN_PLAN_DAYS) {
            return new AdaptivePlan(totalDays, studyDay, "抱佛脚", 4, studyDay,
                new int[] {0, 0, 0, 0}, 15, true, false, cramTasks(today, signature));
        }

        int[] phaseDays = allocatePhaseDays(totalDays);
        int[] boundaries = {
            phaseDays[0],
            phaseDays[0] + phaseDays[1],
            phaseDays[0] + phaseDays[1] + phaseDays[2],
            totalDays
        };
        int phaseIndex = 0;
        while (phaseIndex < boundaries.length - 1 && studyDay > boundaries[phaseIndex]) phaseIndex++;
        int phaseStart = phaseIndex == 0 ? 1 : boundaries[phaseIndex - 1] + 1;
        int phaseDay = Math.max(1, studyDay - phaseStart + 1);
        String[] phaseNames = {"系统学习", "强化巩固", "真题模考", "冲刺"};
        int referenceWeek = 1;
        List<Task> tasks;

        if (studyDay == 0) {
            tasks = Arrays.asList(
                new Task("p" + signature + "-launch-outline", BASIS, "浏览两科教材目录", "标记熟悉、陌生、计算和主体程序类章节", 35),
                new Task("p" + signature + "-launch-test", BUILDING, "完成一次摸底小测", "不用在意分数，只定位薄弱点", 45),
                new Task("p" + signature + "-launch-system", BASIS, "准备错题与公式记录", "只记错因、公式场景和易混项", 25)
            );
        } else if (phaseIndex == 0) {
            tasks = new ArrayList<>(buildFirstPassSchedule(planStart, phaseDays[0], signature).get(studyDay));
            referenceWeek = Math.min(7, Math.max(1,
                (int) Math.ceil(studyDay * 7d / phaseDays[0])));
        } else {
            int groupStart = phaseIndex == 1 ? 7 : phaseIndex == 2 ? 11 : 13;
            int groupSize = phaseIndex == 1 ? 4 : 2;
            int groupIndex = Math.min(groupSize - 1,
                (phaseDay - 1) * groupSize / phaseDays[phaseIndex]);
            WeekPlan reference = WEEKS.get(groupStart + groupIndex);
            referenceWeek = reference.week;
            int weekday = today.getDayOfWeek().getValue() % 7;
            List<Task> phaseTasks = phaseIndex == 1
                ? reinforcementTasks(studyDay, weekday, reference)
                : phaseIndex == 2
                    ? mockTasks(studyDay, weekday, reference)
                    : sprintTasks(studyDay, weekday, reference);
            tasks = prefixTasks(phaseTasks, signature);
        }

        return new AdaptivePlan(totalDays, studyDay, phaseNames[phaseIndex], phaseIndex,
            phaseDay, phaseDays, referenceWeek, false, false, tasks);
    }

    public static List<Task> tasksFor(LocalDate date) {
        if (date.isBefore(STUDY_START)) {
            return Arrays.asList(
                new Task("launch-outline", BASIS, "浏览两科教材目录", "标记熟悉、陌生、计算和主体程序类章节", 35),
                new Task("launch-test", BUILDING, "完成一次摸底小测", "不用在意分数，只定位薄弱点", 45),
                new Task("launch-system", BASIS, "准备错题与公式记录", "只记错因、公式场景和易混项", 25)
            );
        }

        int day = studyDay(date);
        if (day <= 51) return new ArrayList<>(FIRST_PASS_SCHEDULE.get(day));

        WeekPlan week = currentWeek(date);
        int weekday = (6 + day - 1) % 7;
        if ("强化巩固".equals(week.phase)) return reinforcementTasks(day, weekday, week);
        if ("真题模考".equals(week.phase)) return mockTasks(day, weekday, week);
        return sprintTasks(day, weekday, week);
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
        for (int day = 1; day <= 51; day++) {
            List<Task> tasks = FIRST_PASS_SCHEDULE.get(day);
            if (tasks == null || tasks.isEmpty()) {
                throw new IllegalStateException("First-pass Day " + day + " has no study task");
            }
            int plannedMinutes = tasks.stream().mapToInt(task -> task.minutes).sum();
            if (plannedMinutes > capacityForStudyDay(day)) {
                throw new IllegalStateException("First-pass Day " + day + " exceeds its study capacity");
            }
        }
        AdaptivePlan minimum = planFor(STUDY_START, STUDY_START,
            STUDY_START.plusDays(MIN_PLAN_DAYS));
        if (minimum.cram || minimum.totalDays != MIN_PLAN_DAYS || minimum.tasks.isEmpty()) {
            throw new IllegalStateException("Minimum adaptive plan boundary is invalid");
        }
        AdaptivePlan shortPlan = planFor(STUDY_START, STUDY_START,
            STUDY_START.plusDays(MIN_PLAN_DAYS - 1L));
        if (!shortPlan.cram || !"抱佛脚".equals(shortPlan.phase) || shortPlan.tasks.isEmpty()) {
            throw new IllegalStateException("Cram plan boundary is invalid");
        }
        AdaptivePlan minimumCram = planFor(STUDY_START, STUDY_START,
            STUDY_START.plusDays(MIN_CRAM_DAYS));
        if (!minimumCram.cram || minimumCram.tooLate || minimumCram.tasks.isEmpty()) {
            throw new IllegalStateException("Minimum cram plan boundary is invalid");
        }
        AdaptivePlan tooShort = planFor(STUDY_START, STUDY_START,
            STUDY_START.plusDays(MIN_CRAM_DAYS - 1L));
        if (!tooShort.tooLate || !"临考抢救".equals(tooShort.phase) || tooShort.tasks.isEmpty()) {
            throw new IllegalStateException("Last-resort boundary is invalid");
        }
        AdaptivePlan extended = planFor(STUDY_START, STUDY_START,
            STUDY_START.plusDays(140));
        if (extended.cram || extended.phaseDays[0] <= 51 || extended.tasks.isEmpty()) {
            throw new IllegalStateException("Extended adaptive plan boundary is invalid");
        }
    }
}
