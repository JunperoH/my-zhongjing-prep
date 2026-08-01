package com.steady.economist;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int PAPER = Color.rgb(245, 242, 234);
    private static final int CARD = Color.rgb(255, 253, 247);
    private static final int INK = Color.rgb(23, 33, 29);
    private static final int MUTED = Color.rgb(105, 114, 108);
    private static final int GREEN = Color.rgb(31, 93, 77);
    private static final int GREEN_DARK = Color.rgb(22, 70, 59);
    private static final int GREEN_SOFT = Color.rgb(216, 232, 223);
    private static final int CORAL = Color.rgb(227, 111, 71);
    private static final int CORAL_SOFT = Color.rgb(246, 222, 212);
    private static final int MUSTARD = Color.rgb(244, 201, 93);
    private static final int LINE = Color.rgb(220, 216, 205);

    private static final int TODAY = 0;
    private static final int CHAPTERS = 1;
    private static final int ROADMAP = 2;
    private static final int RECORDS = 3;

    private StudyRepository repository;
    private FrameLayout content;
    private final List<TextView> navItems = new ArrayList<>();
    private int currentScreen = TODAY;

    private String chapterSubject = StudyData.BASIS;
    private String chapterPart = "全部";
    private String chapterQuery = "";

    private long timerRemainingMs = 25 * 60 * 1000L;
    private boolean timerRunning = false;
    private CountDownTimer countDownTimer;
    private TextView timerLabel;
    private Button timerToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StudyData.validate();
        repository = new StudyRepository(this);
        getWindow().setStatusBarColor(GREEN_DARK);
        getWindow().setNavigationBarColor(INK);
        buildShell();
        showScreen(TODAY);
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) countDownTimer.cancel();
        super.onDestroy();
    }

    private void buildShell() {
        LinearLayout shell = vbox();
        shell.setBackgroundColor(PAPER);

        LinearLayout top = hbox();
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(18), dp(10), dp(18), dp(10));
        top.setBackgroundColor(GREEN_DARK);
        shell.addView(top, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(64)));

        TextView mark = label("稳", 22, GREEN_DARK, Typeface.BOLD);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(MUSTARD, 40, 0));
        top.addView(mark, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout brand = vbox();
        LinearLayout.LayoutParams brandParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        brandParams.leftMargin = dp(12);
        top.addView(brand, brandParams);
        brand.addView(label("中经备考助手", 18, Color.WHITE, Typeface.BOLD));
        brand.addView(label("2026 中级经济师 · 离线学习", 10, Color.rgb(194, 219, 208), Typeface.NORMAL));

        TextView local = label("● 仅本机", 10, Color.WHITE, Typeface.BOLD);
        local.setPadding(dp(10), dp(6), dp(10), dp(6));
        local.setBackground(round(GREEN, 30, Color.rgb(92, 135, 120)));
        top.addView(local);

        content = new FrameLayout(this);
        shell.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout nav = hbox();
        nav.setPadding(dp(7), dp(4), dp(7), dp(4));
        nav.setBackgroundColor(CARD);
        String[] names = {"今日", "章节", "路线", "记录"};
        for (int index = 0; index < names.length; index++) {
            final int screen = index;
            TextView item = label(names[index], 12, MUTED, Typeface.BOLD);
            item.setGravity(Gravity.CENTER);
            item.setOnClickListener(view -> showScreen(screen));
            navItems.add(item);
            nav.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        shell.addView(nav, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(62)));
        setContentView(shell);
    }

    private void showScreen(int screen) {
        currentScreen = screen;
        content.removeAllViews();
        View view;
        if (screen == CHAPTERS) view = chaptersScreen();
        else if (screen == ROADMAP) view = roadmapScreen();
        else if (screen == RECORDS) view = recordsScreen();
        else view = todayScreen();
        content.addView(view);
        for (int index = 0; index < navItems.size(); index++) {
            TextView item = navItems.get(index);
            boolean selected = index == screen;
            item.setTextColor(selected ? GREEN : MUTED);
            item.setBackground(selected ? round(GREEN_SOFT, 24, 0) : null);
        }
    }

    private View todayScreen() {
        LinearLayout body = scrollBody();
        LocalDate today = LocalDate.now();
        LocalDate exam = repository.getExamDate();
        LocalDate planStart = repository.getPlanStart();
        StudyData.AdaptivePlan plan = StudyData.planFor(today, planStart, exam);
        int studyDay = plan.studyDay;
        int planWeek = Math.max(1, (Math.max(studyDay, 1) - 1) / 7 + 1);
        long daysLeft = Math.max(0, ChronoUnit.DAYS.between(today, exam));

        LinearLayout hero = card(GREEN_DARK, 22);
        hero.setPadding(dp(20), dp(20), dp(20), dp(18));
        body.addView(hero, cardParams(0, 0, 0, 14));
        String dayText = studyDay == 0 ? "明天 Day 01" : String.format(Locale.CHINA, "Day %02d", studyDay);
        TextView dayBadge = label(dayText + " · 第" + planWeek + "周 · " + plan.phase, 11, INK, Typeface.BOLD);
        dayBadge.setPadding(dp(10), dp(6), dp(10), dp(6));
        dayBadge.setBackground(round(MUSTARD, 20, 0));
        hero.addView(dayBadge, wrap());
        hero.addView(spacer(14));
        hero.addView(label("距离考试还有", 15, Color.rgb(204, 224, 215), Typeface.NORMAL));
        hero.addView(label(daysLeft + " 天", 48, Color.WHITE, Typeface.BOLD));
        hero.addView(label(plan.tooLate
            ? "连应急计划都来不及了，建议调整考试日期。"
            : plan.cram
                ? "时间不足，还是抱佛脚吧：高频、公式、真题优先。"
                : "第一轮全部学过，第二轮真正掌握。",
            13, Color.rgb(204, 224, 215), Typeface.NORMAL));
        hero.addView(spacer(18));
        int progress = Math.max(0, Math.min(100,
            Math.round(studyDay * 100f / Math.max(plan.totalDays, 1))));
        LinearLayout progressHeader = hbox();
        progressHeader.addView(label(plan.totalDays + "天动态备考进度 · 本机计算", 11, Color.WHITE, Typeface.BOLD), weight());
        progressHeader.addView(label(progress + "%", 12, MUSTARD, Typeface.BOLD));
        hero.addView(progressHeader, matchWrap());
        ProgressBar progressBar = progress(progress, MUSTARD);
        hero.addView(progressBar, paramsMatch(dp(9), 7, 0, 0, 0));

        LinearLayout examCard = card(CARD, 16);
        examCard.setGravity(Gravity.CENTER_VERTICAL);
        examCard.setOrientation(LinearLayout.HORIZONTAL);
        examCard.setPadding(dp(17), dp(14), dp(12), dp(14));
        body.addView(examCard, cardParams(0, 0, 0, 14));
        LinearLayout examCopy = vbox();
        examCopy.addView(label("目标考试日", 10, MUTED, Typeface.BOLD));
        examCopy.addView(label(exam.getYear() + "年" + exam.getMonthValue() + "月" + exam.getDayOfMonth() + "日", 17, INK, Typeface.BOLD));
        examCard.addView(examCopy, weight());
        Button changeDate = smallButton("修改", GREEN, Color.WHITE);
        changeDate.setOnClickListener(view -> pickExamDate(exam));
        examCard.addView(changeDate);

        if (plan.tooLate) {
            LinearLayout warning = card(Color.rgb(255, 224, 218), 15);
            warning.setPadding(dp(16), dp(14), dp(16), dp(14));
            warning.addView(label("连应急计划都来不及了", 18, Color.rgb(145, 45, 28), Typeface.BOLD));
            warning.addView(label("应急计划至少需要" + StudyData.MIN_CRAM_DAYS + "天；当前只有"
                + plan.totalDays + "天。建议调整考试日期；若仍参加，只保留临考抢救清单。",
                11, Color.rgb(145, 45, 28), Typeface.NORMAL));
            body.addView(warning, cardParams(0, 0, 0, 14));
        } else if (plan.cram) {
            LinearLayout warning = card(Color.rgb(255, 239, 210), 15);
            warning.setPadding(dp(16), dp(14), dp(16), dp(14));
            warning.addView(label("还是抱佛脚吧", 18, Color.rgb(145, 82, 20), Typeface.BOLD));
            warning.addView(label("完整计划至少需要" + StudyData.MIN_PLAN_DAYS + "天；当前只有"
                + plan.totalDays + "天，已切换为高频考点、公式和真题优先的应急计划。",
                11, Color.rgb(145, 82, 20), Typeface.NORMAL));
            body.addView(warning, cardParams(0, 0, 0, 14));
        }

        sectionTitle(body, "今日清单", plan.tooLate
            ? "不再排完整计划，只保留临考抢救清单"
            : plan.cram
                ? "高频、公式和真题优先"
                : "工作日标准负荷、周五减量、周末加量");
        List<StudyData.Task> tasks = plan.tasks;
        for (StudyData.Task task : tasks) body.addView(taskCard(task), cardParams(0, 0, 0, 10));

        sectionTitle(body, "专注计时", "25分钟只做一件事");
        LinearLayout timerCard = card(CARD, 18);
        timerCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        body.addView(timerCard, cardParams(0, 0, 0, 14));
        timerLabel = label(formatTimer(timerRemainingMs), 38, GREEN, Typeface.BOLD);
        timerLabel.setGravity(Gravity.CENTER);
        timerCard.addView(timerLabel, matchWrap());
        LinearLayout timerActions = hbox();
        timerActions.setGravity(Gravity.CENTER);
        timerActions.setPadding(0, dp(12), 0, 0);
        timerToggle = smallButton(timerRunning ? "暂停" : "开始专注", timerRunning ? CORAL : GREEN, Color.WHITE);
        timerToggle.setOnClickListener(view -> {
            if (timerRunning) pauseTimer(); else startTimer();
        });
        Button reset = smallButton("重置", PAPER, INK);
        reset.setOnClickListener(view -> resetTimer());
        timerActions.addView(timerToggle);
        LinearLayout.LayoutParams resetParams = wrap();
        resetParams.leftMargin = dp(10);
        timerActions.addView(reset, resetParams);
        timerCard.addView(timerActions);

        sectionTitle(body, "学习进度", "记录一次学习后自动累计");
        body.addView(progressCard(StudyData.BASIS, "经济基础知识", 120, GREEN), cardParams(0, 0, 0, 9));
        body.addView(progressCard(StudyData.BUILDING, "建筑与房地产经济", 100, CORAL), cardParams(0, 0, 0, 22));
        return parentScroll(body);
    }

    private View taskCard(StudyData.Task task) {
        LinearLayout row = card(CARD, 14);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        CheckBox checkBox = new CheckBox(this);
        checkBox.setChecked(repository.isTaskChecked(task.id));
        checkBox.setButtonTintList(new ColorStateList(
            new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
            new int[]{GREEN, MUTED}
        ));
        row.addView(checkBox, new LinearLayout.LayoutParams(dp(44), dp(44)));
        LinearLayout copy = vbox();
        TextView title = label(task.title, 14, INK, Typeface.BOLD);
        TextView detail = label(task.detail, 11, MUTED, Typeface.NORMAL);
        copy.addView(title);
        copy.addView(detail);
        row.addView(copy, weight());
        TextView minutes = label(task.minutes + "′", 11, task.subject.equals(StudyData.BASIS) ? GREEN : CORAL, Typeface.BOLD);
        row.addView(minutes);
        Runnable applyState = () -> {
            float alpha = checkBox.isChecked() ? 0.48f : 1f;
            title.setAlpha(alpha);
            detail.setAlpha(alpha);
        };
        applyState.run();
        checkBox.setOnCheckedChangeListener((button, checked) -> {
            repository.setTaskChecked(task.id, checked);
            applyState.run();
        });
        row.setOnClickListener(view -> checkBox.setChecked(!checkBox.isChecked()));
        return row;
    }

    private View progressCard(String subject, String name, int targetHours, int color) {
        LinearLayout block = card(CARD, 14);
        block.setPadding(dp(16), dp(14), dp(16), dp(14));
        int minutes = repository.totalMinutes(subject);
        int progress = Math.min(100, Math.round(minutes * 100f / (targetHours * 60)));
        LinearLayout top = hbox();
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(label(name, 13, INK, Typeface.BOLD), weight());
        top.addView(label(String.format(Locale.CHINA, "%.1f / %d小时", minutes / 60f, targetHours), 11, color, Typeface.BOLD));
        block.addView(top);
        block.addView(progress(progress, color), paramsMatch(dp(7), 10, 0, 0, 0));
        return block;
    }

    private View chaptersScreen() {
        LinearLayout body = scrollBody();
        sectionTitle(body, "49章知识地图", "查看建议时长、学习类型与关联主体");

        LinearLayout tabs = hbox();
        Button basis = smallButton("经济基础 37章", chapterSubject.equals(StudyData.BASIS) ? GREEN : CARD,
            chapterSubject.equals(StudyData.BASIS) ? Color.WHITE : INK);
        Button building = smallButton("建筑房地产 12章", chapterSubject.equals(StudyData.BUILDING) ? CORAL : CARD,
            chapterSubject.equals(StudyData.BUILDING) ? Color.WHITE : INK);
        basis.setOnClickListener(view -> {
            chapterSubject = StudyData.BASIS;
            chapterPart = "全部";
            showScreen(CHAPTERS);
        });
        building.setOnClickListener(view -> {
            chapterSubject = StudyData.BUILDING;
            chapterPart = "全部";
            showScreen(CHAPTERS);
        });
        tabs.addView(basis, weight());
        LinearLayout.LayoutParams secondTab = weight();
        secondTab.leftMargin = dp(8);
        tabs.addView(building, secondTab);
        body.addView(tabs, cardParams(0, 0, 0, 12));

        EditText search = input("搜索考点：弹性、净现值、合同", InputType.TYPE_CLASS_TEXT);
        search.setText(chapterQuery);
        search.setSingleLine(true);
        body.addView(search, cardParams(0, 0, 0, 10));

        Set<String> partSet = new LinkedHashSet<>();
        partSet.add("全部");
        for (StudyData.Chapter chapter : StudyData.CHAPTERS) {
            if (chapter.subject.equals(chapterSubject)) partSet.add(chapter.part);
        }
        List<String> parts = new ArrayList<>(partSet);
        if (!parts.contains(chapterPart)) chapterPart = "全部";
        Spinner spinner = spinner(parts);
        spinner.setSelection(parts.indexOf(chapterPart));
        body.addView(spinner, cardParams(0, 0, 0, 10));

        TextView count = label("", 11, MUTED, Typeface.BOLD);
        body.addView(count, cardParams(0, 4, 0, 8));
        LinearLayout list = vbox();
        body.addView(list, matchWrap());

        spinner.setOnItemSelectedListener(new SimpleItemSelectedListener(position -> {
            String selected = parts.get(position);
            if (!selected.equals(chapterPart)) {
                chapterPart = selected;
                renderChapters(list, count);
            }
        }));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int countValue) {
                chapterQuery = s.toString();
                renderChapters(list, count);
            }
            @Override public void afterTextChanged(Editable editable) {}
        });
        renderChapters(list, count);
        body.addView(label("章节结构按现行考试体系整理，请用2026最新版教材核对当年微调。", 10, MUTED, Typeface.NORMAL), cardParams(0, 12, 0, 24));
        return parentScroll(body);
    }

    private void renderChapters(LinearLayout list, TextView count) {
        list.removeAllViews();
        String query = chapterQuery.trim().toLowerCase(Locale.CHINA);
        int shown = 0;
        for (StudyData.Chapter chapter : StudyData.CHAPTERS) {
            if (!chapter.subject.equals(chapterSubject)) continue;
            if (!chapterPart.equals("全部") && !chapter.part.equals(chapterPart)) continue;
            boolean matches = query.isEmpty() || chapter.title.toLowerCase(Locale.CHINA).contains(query);
            if (!matches) {
                for (String point : chapter.points) {
                    if (point.toLowerCase(Locale.CHINA).contains(query)) {
                        matches = true;
                        break;
                    }
                }
            }
            if (!matches) continue;
            list.addView(chapterCard(chapter), cardParams(0, 0, 0, 9));
            shown++;
        }
        count.setText("当前显示 " + shown + " 章");
        if (shown == 0) {
            TextView empty = label("没有找到相关章节，换个关键词试试。", 13, MUTED, Typeface.NORMAL);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(32), 0, dp(32));
            list.addView(empty, matchWrap());
        }
    }

    private View chapterCard(StudyData.Chapter chapter) {
        LinearLayout block = card(CARD, 14);
        LinearLayout header = hbox();
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(13), dp(12), dp(13));
        TextView number = label(String.format(Locale.CHINA, "%02d", chapter.number), 20, CORAL, Typeface.BOLD);
        header.addView(number, new LinearLayout.LayoutParams(dp(42), ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout copy = vbox();
        copy.addView(label("第" + chapter.number + "章 · " + chapter.part, 9, MUTED, Typeface.NORMAL));
        copy.addView(label(chapter.title, 14, INK, Typeface.BOLD));
        header.addView(copy, weight());
        int tagColor = chapter.priority.equals("核心计算") ? MUSTARD : chapter.priority.equals("高频") ? CORAL_SOFT : GREEN_SOFT;
        TextView priority = label(chapter.priority, 9, INK, Typeface.BOLD);
        priority.setPadding(dp(8), dp(5), dp(8), dp(5));
        priority.setBackground(round(tagColor, 20, 0));
        header.addView(priority);
        TextView expand = label("＋", 19, INK, Typeface.NORMAL);
        LinearLayout.LayoutParams expandParams = wrap();
        expandParams.leftMargin = dp(8);
        header.addView(expand, expandParams);
        block.addView(header, matchWrap());

        LinearLayout details = vbox();
        details.setPadding(dp(56), 0, dp(14), dp(16));
        details.setVisibility(View.GONE);
        details.addView(label("重要考点", 10, GREEN, Typeface.BOLD));
        for (String point : chapter.points) {
            TextView bullet = label("•  " + point, 12, MUTED, Typeface.NORMAL);
            bullet.setPadding(0, dp(6), 0, 0);
            details.addView(bullet);
        }
        String advice = "建议 " + chapter.minutes + " 分钟｜" + chapter.mode
            + "\n关联主体：" + chapter.entities + "｜完成后按1·3·7天复习";
        TextView adviceText = label(advice, 10, INK, Typeface.BOLD);
        adviceText.setPadding(dp(10), dp(9), dp(10), dp(9));
        adviceText.setBackground(round(PAPER, 8, 0));
        details.addView(adviceText, paramsMatch(ViewGroup.LayoutParams.WRAP_CONTENT, 12, 0, 0, 0));
        block.addView(details, matchWrap());
        header.setOnClickListener(view -> {
            boolean open = details.getVisibility() == View.VISIBLE;
            details.setVisibility(open ? View.GONE : View.VISIBLE);
            expand.setText(open ? "＋" : "×");
        });
        return block;
    }

    private View roadmapScreen() {
        LinearLayout body = scrollBody();
        LocalDate today = LocalDate.now();
        StudyData.AdaptivePlan plan = StudyData.planFor(
            today, repository.getPlanStart(), repository.getExamDate());
        sectionTitle(body, plan.totalDays + "天动态路线图",
            "工作日标准负荷、周五减量、周末加量；全程本机离线计算");
        LinearLayout phases = card(GREEN_DARK, 18);
        phases.setPadding(dp(16), dp(15), dp(16), dp(15));
        phases.addView(label("四阶段出口", 11, MUSTARD, Typeface.BOLD));
        phases.addView(label(plan.phaseSummary(), 14, Color.WHITE, Typeface.BOLD));
        body.addView(phases, cardParams(0, 0, 0, 16));

        for (StudyData.WeekPlan week : StudyData.WEEKS) {
            boolean active = week.week == plan.referenceWeek;
            LinearLayout block = card(active ? GREEN_SOFT : CARD, 15);
            block.setPadding(dp(16), dp(15), dp(16), dp(15));
            LinearLayout heading = hbox();
            heading.setGravity(Gravity.CENTER_VERTICAL);
            TextView badge = label(String.format(Locale.CHINA, "W%02d", week.week), 13, active ? Color.WHITE : GREEN, Typeface.BOLD);
            badge.setPadding(dp(9), dp(6), dp(9), dp(6));
            badge.setBackground(round(active ? GREEN : PAPER, 22, 0));
            heading.addView(badge);
            LinearLayout title = vbox();
            title.addView(label("内容批次 W" + String.format(Locale.CHINA, "%02d", week.week) + " · 按目标日动态映射", 10, MUTED, Typeface.NORMAL));
            title.addView(label(week.phase, 14, INK, Typeface.BOLD));
            LinearLayout.LayoutParams titleParams = weight();
            titleParams.leftMargin = dp(10);
            heading.addView(title, titleParams);
            block.addView(heading);
            block.addView(divider(12));
            block.addView(planLine("经济基础", week.basis, GREEN));
            block.addView(planLine("建筑房地产", week.building, CORAL));
            TextView target = label("本周验收｜" + week.target, 11, INK, Typeface.BOLD);
            target.setPadding(dp(10), dp(10), dp(10), dp(10));
            target.setBackground(round(MUSTARD, 8, 0));
            block.addView(target, paramsMatch(ViewGroup.LayoutParams.WRAP_CONTENT, 10, 0, 0, 0));
            body.addView(block, cardParams(0, 0, 0, 10));
        }
        body.addView(spacer(18));
        return parentScroll(body);
    }

    private View planLine(String label, String value, int color) {
        LinearLayout row = vbox();
        TextView heading = this.label(label, 10, color, Typeface.BOLD);
        row.addView(heading);
        TextView content = this.label(value, 12, MUTED, Typeface.NORMAL);
        content.setPadding(0, dp(3), 0, dp(9));
        row.addView(content);
        return row;
    }

    private View recordsScreen() {
        LinearLayout body = scrollBody();
        sectionTitle(body, "学习记录", "结果保存在手机本地");

        LinearLayout form = card(GREEN_DARK, 18);
        form.setPadding(dp(16), dp(16), dp(16), dp(16));
        form.addView(label("记一次学习", 19, Color.WHITE, Typeface.BOLD));
        form.addView(label("用半分钟留下真实记录", 10, Color.rgb(194, 219, 208), Typeface.NORMAL));
        Spinner subject = spinner(java.util.Arrays.asList("经济基础知识", "建筑与房地产经济"));
        form.addView(subject, paramsMatch(ViewGroup.LayoutParams.WRAP_CONTENT, 14, 0, 0, 0));
        LinearLayout numbers = hbox();
        EditText minutes = numericInput("分钟", "60");
        EditText questions = numericInput("题数", "20");
        EditText accuracy = numericInput("正确率", "70");
        numbers.addView(minutes, weight());
        LinearLayout.LayoutParams numberParams = weight();
        numberParams.leftMargin = dp(7);
        numbers.addView(questions, numberParams);
        LinearLayout.LayoutParams accuracyParams = weight();
        accuracyParams.leftMargin = dp(7);
        numbers.addView(accuracy, accuracyParams);
        form.addView(numbers, paramsMatch(ViewGroup.LayoutParams.WRAP_CONTENT, 8, 0, 0, 0));
        Button save = smallButton("保存今日记录", MUSTARD, INK);
        save.setOnClickListener(view -> {
            int minuteValue = parseNumber(minutes, 0);
            int questionValue = parseNumber(questions, 0);
            int accuracyValue = parseNumber(accuracy, -1);
            if (minuteValue <= 0 || accuracyValue < 0 || accuracyValue > 100) {
                toast("请填写有效的学习分钟和0—100正确率");
                return;
            }
            repository.addLog(subject.getSelectedItemPosition() == 0 ? StudyData.BASIS : StudyData.BUILDING,
                minuteValue, Math.max(0, questionValue), accuracyValue);
            toast("学习记录已保存在手机本地");
            showScreen(RECORDS);
        });
        form.addView(save, paramsMatch(ViewGroup.LayoutParams.WRAP_CONTENT, 12, 0, 0, 0));
        body.addView(form, cardParams(0, 0, 0, 18));

        List<StudyRepository.LogEntry> logs = repository.getLogs();
        sectionTitle(body, "最近学习", logs.size() + " 条记录 · 累计 " + formatMinutes(repository.totalMinutes(null)));
        if (logs.isEmpty()) {
            body.addView(emptyCard("第一次学习结束后，从这里开始积累。真实的1小时，比计划里的10小时更有力量。"), cardParams(0, 0, 0, 14));
        } else {
            for (StudyRepository.LogEntry entry : logs) {
                body.addView(logRow(entry), cardParams(0, 0, 0, 8));
            }
        }

        sectionTitle(body, "错题回炉", "只记为什么错，不要大段抄题");
        LinearLayout noteForm = card(CARD, 14);
        noteForm.setPadding(dp(12), dp(12), dp(12), dp(12));
        Spinner noteSubject = spinner(java.util.Arrays.asList("经济基础", "专业课"));
        noteForm.addView(noteSubject, matchWrap());
        EditText noteText = input("例如：需求价格弹性方向判断", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        noteForm.addView(noteText, paramsMatch(ViewGroup.LayoutParams.WRAP_CONTENT, 8, 0, 0, 0));
        Button addNote = smallButton("加入复习队列", INK, Color.WHITE);
        addNote.setOnClickListener(view -> {
            String value = noteText.getText().toString().trim();
            if (value.isEmpty()) {
                toast("请先填写错因或薄弱点");
                return;
            }
            repository.addNote(noteSubject.getSelectedItemPosition() == 0 ? StudyData.BASIS : StudyData.BUILDING, value);
            toast("已加入错题回炉");
            showScreen(RECORDS);
        });
        noteForm.addView(addNote, paramsMatch(ViewGroup.LayoutParams.WRAP_CONTENT, 9, 0, 0, 0));
        body.addView(noteForm, cardParams(0, 0, 0, 10));

        List<StudyRepository.WrongNote> notes = repository.getNotes();
        if (notes.isEmpty()) {
            body.addView(emptyCard("第1、3、7天各复习一次；真正掌握后再勾选完成。"), cardParams(0, 0, 0, 20));
        } else {
            for (StudyRepository.WrongNote note : notes) {
                body.addView(noteRow(note), cardParams(0, 0, 0, 8));
            }
            body.addView(spacer(18));
        }
        return parentScroll(body);
    }

    private View logRow(StudyRepository.LogEntry entry) {
        LinearLayout row = card(CARD, 13);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(11), dp(10), dp(11));
        TextView mark = label(entry.subject.equals(StudyData.BASIS) ? "基" : "专", 11, Color.WHITE, Typeface.BOLD);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(entry.subject.equals(StudyData.BASIS) ? GREEN : CORAL, 34, 0));
        row.addView(mark, new LinearLayout.LayoutParams(dp(34), dp(34)));
        LinearLayout copy = vbox();
        copy.addView(label(entry.subject.equals(StudyData.BASIS) ? "经济基础" : "建筑与房地产", 13, INK, Typeface.BOLD));
        copy.addView(label(entry.date.replace('-', '.') + " · " + entry.questions + "题 · 正确率" + entry.accuracy + "%", 10, MUTED, Typeface.NORMAL));
        LinearLayout.LayoutParams copyParams = weight();
        copyParams.leftMargin = dp(10);
        row.addView(copy, copyParams);
        row.addView(label(formatMinutes(entry.minutes), 11, GREEN, Typeface.BOLD));
        Button delete = smallButton("×", Color.TRANSPARENT, MUTED);
        delete.setOnClickListener(view -> {
            repository.deleteLog(entry.id);
            showScreen(RECORDS);
        });
        row.addView(delete);
        return row;
    }

    private View noteRow(StudyRepository.WrongNote note) {
        LinearLayout row = card(CARD, 13);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(10), dp(8), dp(10));
        CheckBox reviewed = new CheckBox(this);
        reviewed.setChecked(note.reviewed);
        reviewed.setButtonTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}}, new int[]{GREEN, MUTED}));
        row.addView(reviewed, new LinearLayout.LayoutParams(dp(42), dp(42)));
        TextView content = label(note.text, 12, note.reviewed ? MUTED : INK, note.reviewed ? Typeface.NORMAL : Typeface.BOLD);
        content.setAlpha(note.reviewed ? 0.55f : 1f);
        row.addView(content, weight());
        TextView subject = label(note.subject.equals(StudyData.BASIS) ? "基础" : "专业", 9,
            note.subject.equals(StudyData.BASIS) ? GREEN : CORAL, Typeface.BOLD);
        row.addView(subject);
        Button delete = smallButton("×", Color.TRANSPARENT, MUTED);
        delete.setOnClickListener(view -> {
            repository.deleteNote(note.id);
            showScreen(RECORDS);
        });
        row.addView(delete);
        reviewed.setOnCheckedChangeListener((button, checked) -> {
            repository.setNoteReviewed(note.id, checked);
            content.setTextColor(checked ? MUTED : INK);
            content.setAlpha(checked ? 0.55f : 1f);
            content.setTypeface(Typeface.DEFAULT, checked ? Typeface.NORMAL : Typeface.BOLD);
        });
        return row;
    }

    private void pickExamDate(LocalDate current) {
        DatePickerDialog dialog = new DatePickerDialog(this, (picker, year, month, day) -> {
            LocalDate selected = LocalDate.of(year, month + 1, day);
            repository.setExamDate(selected);
            long availableDays = Math.max(0,
                ChronoUnit.DAYS.between(repository.getPlanStart(), selected));
            if (availableDays < StudyData.MIN_CRAM_DAYS) {
                new AlertDialog.Builder(this)
                    .setTitle("连应急计划都来不及了")
                    .setMessage("应急计划至少需要" + StudyData.MIN_CRAM_DAYS + "天；当前只有"
                        + availableDays + "天。\n\n建议调整考试日期；若仍参加，只保留临考抢救清单。")
                    .setPositiveButton("知道了", null)
                    .show();
            } else if (availableDays < StudyData.MIN_PLAN_DAYS) {
                new AlertDialog.Builder(this)
                    .setTitle("复习时间太短")
                    .setMessage("完整复习至少需要" + StudyData.MIN_PLAN_DAYS + "天；当前只有"
                        + availableDays + "天，还是抱佛脚吧。\n\n已切换为高频考点、公式和真题优先的应急计划。")
                    .setPositiveButton("知道了", null)
                    .show();
            } else {
                Toast.makeText(this, "计划已按考试日期在本机重新计算", Toast.LENGTH_SHORT).show();
            }
            showScreen(TODAY);
        }, current.getYear(), current.getMonthValue() - 1, current.getDayOfMonth());
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() + 24 * 60 * 60 * 1000L);
        dialog.show();
    }

    private void startTimer() {
        timerRunning = true;
        if (timerToggle != null) {
            timerToggle.setText("暂停");
            timerToggle.setBackground(round(CORAL, 28, 0));
        }
        countDownTimer = new CountDownTimer(timerRemainingMs, 1000) {
            @Override public void onTick(long millisUntilFinished) {
                timerRemainingMs = millisUntilFinished;
                if (timerLabel != null) timerLabel.setText(formatTimer(timerRemainingMs));
            }
            @Override public void onFinish() {
                timerRunning = false;
                timerRemainingMs = 25 * 60 * 1000L;
                if (timerLabel != null) timerLabel.setText("25:00");
                if (timerToggle != null) {
                    timerToggle.setText("开始专注");
                    timerToggle.setBackground(round(GREEN, 28, 0));
                }
                toast("完成一次25分钟专注，休息一下吧");
            }
        }.start();
    }

    private void pauseTimer() {
        timerRunning = false;
        if (countDownTimer != null) countDownTimer.cancel();
        if (timerToggle != null) {
            timerToggle.setText("继续");
            timerToggle.setBackground(round(GREEN, 28, 0));
        }
    }

    private void resetTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        timerRunning = false;
        timerRemainingMs = 25 * 60 * 1000L;
        if (timerLabel != null) timerLabel.setText("25:00");
        if (timerToggle != null) {
            timerToggle.setText("开始专注");
            timerToggle.setBackground(round(GREEN, 28, 0));
        }
    }

    private String formatTimer(long millis) {
        long totalSeconds = Math.max(0, millis / 1000);
        return String.format(Locale.CHINA, "%02d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    private String formatMinutes(int minutes) {
        if (minutes < 60) return minutes + "分钟";
        int hours = minutes / 60;
        int rest = minutes % 60;
        return rest == 0 ? hours + "小时" : hours + "小时" + rest + "分";
    }

    private int parseNumber(EditText input, int fallback) {
        try {
            return Integer.parseInt(input.getText().toString().trim());
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private void sectionTitle(LinearLayout parent, String title, String subtitle) {
        LinearLayout block = vbox();
        block.setPadding(0, dp(12), 0, dp(10));
        block.addView(label(title, 24, INK, Typeface.BOLD));
        block.addView(label(subtitle, 11, MUTED, Typeface.NORMAL));
        parent.addView(block, matchWrap());
    }

    private View emptyCard(String text) {
        TextView empty = label(text, 12, MUTED, Typeface.NORMAL);
        empty.setPadding(dp(16), dp(16), dp(16), dp(16));
        empty.setBackground(round(CARD, 13, LINE));
        return empty;
    }

    private ProgressBar progress(int value, int color) {
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgress(value);
        bar.setProgressTintList(ColorStateList.valueOf(color));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(Color.rgb(225, 221, 211)));
        return bar;
    }

    private EditText numericInput(String hint, String value) {
        EditText input = input(hint, InputType.TYPE_CLASS_NUMBER);
        input.setText(value);
        input.setGravity(Gravity.CENTER);
        return input;
    }

    private EditText input(String hint, int type) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setTextColor(INK);
        input.setHintTextColor(MUTED);
        input.setTextSize(13);
        input.setInputType(type);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        input.setBackground(round(CARD, 10, LINE));
        return input;
    }

    private Spinner spinner(List<String> values) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setPadding(dp(7), dp(2), dp(7), dp(2));
        spinner.setBackground(round(CARD, 10, LINE));
        return spinner;
    }

    private Button smallButton(String text, int background, int foreground) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(11);
        button.setTextColor(foreground);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setAllCaps(false);
        button.setMinHeight(0);
        button.setMinWidth(0);
        button.setPadding(dp(14), dp(8), dp(14), dp(8));
        button.setBackground(round(background, 28, background == Color.TRANSPARENT ? 0 : background));
        return button;
    }

    private TextView label(String text, float size, int color, int style) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, style);
        view.setLineSpacing(0, 1.18f);
        return view;
    }

    private LinearLayout vbox() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout hbox() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        return layout;
    }

    private LinearLayout card(int color, int radius) {
        LinearLayout layout = vbox();
        layout.setBackground(round(color, radius, LINE));
        return layout;
    }

    private LinearLayout scrollBody() {
        LinearLayout body = vbox();
        body.setPadding(dp(16), dp(15), dp(16), dp(8));
        return body;
    }

    private ScrollView parentScroll(LinearLayout body) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private View spacer(int height) {
        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(1, dp(height)));
        return spacer;
    }

    private View divider(int topMargin) {
        View line = new View(this);
        line.setBackgroundColor(LINE);
        line.setLayoutParams(paramsMatch(dp(1), topMargin, 0, 8, 0));
        return line;
    }

    private GradientDrawable round(int color, int radiusDp, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    private LinearLayout.LayoutParams cardParams(int left, int top, int right, int bottom) {
        return paramsMatch(ViewGroup.LayoutParams.WRAP_CONTENT, top, left, bottom, right);
    }

    private LinearLayout.LayoutParams paramsMatch(int height, int top, int left, int bottom, int right) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class SimpleItemSelectedListener implements android.widget.AdapterView.OnItemSelectedListener {
        interface Callback { void onSelected(int position); }
        private final Callback callback;
        SimpleItemSelectedListener(Callback callback) { this.callback = callback; }
        @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
            callback.onSelected(position);
        }
        @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
    }
}
