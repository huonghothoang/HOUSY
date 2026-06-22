package views.admin;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import models.Users;
import models.Ledgers;
import models.Balances;
import models.Tags;
import services.FinanceService;
import dao.TagsDAO;
import dao.BalancesDAO;
import services.LanguageManager;

public class Finance extends StackPane {

    private VBox mainContainer;
    private Label headerBudget;
    private TextField financeName, financeAmount;
    private ComboBox<String> financeCategory;
    private Button recordFinBtn, typeExpBtn, typeIncBtn;
    private Label finNameLabel;

    private TableView<TransactionData> table;
    private ObservableList<TransactionData> masterData = FXCollections.observableArrayList();
    private FilteredList<TransactionData> filteredData;

    private PieChart donutChartExp, donutChartInc;
    private LineChart<String, Number> lineChart;

    private StackPane modalOverlay;

    private String currentFinType = "expense";

    private Users currentUser;
    private FinanceService financeService;
    private TagsDAO tagsDAO;
    private BalancesDAO balancesDAO;
    private Map<String, Integer> categoryMap = new HashMap<>();

    public Finance(Users currentUser) {
        this.currentUser = currentUser;
        this.financeService = new FinanceService();
        this.tagsDAO = new TagsDAO();
        this.balancesDAO = new BalancesDAO();

        this.getStyleClass().add("fin-root-container");

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("fin-main-scroll");

        mainContainer = new VBox(40);
        mainContainer.setPadding(new Insets(30));
        mainContainer.getStyleClass().add("fin-main-layout");

        filteredData = new FilteredList<>(masterData, p -> true);

        mainContainer.getChildren().add(createHeaderBar());
        mainContainer.getChildren().add(createInputSection());
        mainContainer.getChildren().add(createDonutsRow());
        mainContainer.getChildren().add(createLineChartSection());
        mainContainer.getChildren().add(createHistorySection());

        scrollPane.setContent(mainContainer);

        modalOverlay = new StackPane();
        modalOverlay.getStyleClass().add("fin-modal-overlay");
        modalOverlay.setVisible(false);

        this.getChildren().addAll(scrollPane, modalOverlay);

        setTransactionType("expense");
        refreshUI();
    }

    private HBox createHeaderBar() {
        HBox h = new HBox();
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("fin-header-row");

        VBox texts = new VBox(5);
        Label t1 = new Label(LanguageManager.get("finance.management"));
        t1.getStyleClass().add("fin-header-title");
        Label t2 = new Label(LanguageManager.get("track.income"));
        t2.getStyleClass().add("fin-header-subtitle");
        texts.getChildren().addAll(t1, t2);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox budgetBox = new VBox(5);
        budgetBox.setAlignment(Pos.CENTER_RIGHT);
        Label bl = new Label(LanguageManager.get("current.balance"));
        bl.getStyleClass().add("fin-budget-label");
        headerBudget = new Label("0 VNĐ");
        headerBudget.getStyleClass().add("fin-budget-value");
        budgetBox.getChildren().addAll(bl, headerBudget);

        h.getChildren().addAll(texts, spacer, budgetBox);
        return h;
    }

    private VBox createInputSection() {
        VBox section = new VBox(20);
        section.setAlignment(Pos.CENTER);
        section.getStyleClass().add("fin-input-card");
        section.setMaxWidth(1000);

        Label t = new Label(LanguageManager.get("log.transaction"));
        t.getStyleClass().add("fin-section-title");

        HBox toggle = new HBox(0);
        toggle.setAlignment(Pos.CENTER);
        typeExpBtn = new Button(LanguageManager.get("expense"));
        typeIncBtn = new Button(LanguageManager.get("income"));
        typeExpBtn.getStyleClass().add("fin-type-btn-left");
        typeIncBtn.getStyleClass().add("fin-type-btn-right");

        typeExpBtn.setOnAction(e -> setTransactionType("expense"));
        typeIncBtn.setOnAction(e -> setTransactionType("income"));
        toggle.getChildren().addAll(typeExpBtn, typeIncBtn);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);

        finNameLabel = new Label();
        finNameLabel.getStyleClass().add("fin-input-label");
        financeName = new TextField();
        financeName.getStyleClass().add("fin-input-field");
        financeName.setPromptText(LanguageManager.get("enter.details"));
        financeName.setPrefWidth(250);

        Label al = new Label(LanguageManager.get("amount"));
        al.getStyleClass().add("fin-input-label");
        financeAmount = new TextField();
        financeAmount.getStyleClass().add("fin-input-field");
        financeAmount.setPromptText(LanguageManager.get("enter.amount"));
        financeAmount.setPrefWidth(180);

        Label cl = new Label(LanguageManager.get("category"));
        cl.getStyleClass().add("fin-input-label");
        financeCategory = new ComboBox<>();
        financeCategory.getStyleClass().add("fin-input-combo");
        financeCategory.setPrefWidth(220);
        financeCategory.setMaxWidth(Region.USE_PREF_SIZE);
        financeCategory.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String s) {
                if (s == null) return "";
                if (s.equals("Tiền chợ")) return LanguageManager.get("grocery");
                if (s.equals("Tiền học")) return LanguageManager.get("tuition");
                if (s.equals("Điện nước")) return LanguageManager.get("utility");
                if (s.equals("Giải trí")) return LanguageManager.get("entertainment");
                if (s.equals("Sắm sửa")) return LanguageManager.get("shopping.chore");
                if (s.equals("Lương")) return LanguageManager.get("salary");
                if (s.equals("Thưởng")) return LanguageManager.get("bonus");
                if (s.equals("Kinh doanh")) return LanguageManager.get("business");
                if (s.equals("Quà tặng")) return LanguageManager.get("gift");
                if (s.equals("Khác")) return LanguageManager.get("other");
                return s;
            }
            @Override public String fromString(String s) { return s; }
        });

        grid.add(finNameLabel, 0, 0); grid.add(financeName, 0, 1);
        grid.add(al, 1, 0);         grid.add(financeAmount, 1, 1);
        grid.add(cl, 2, 0);         grid.add(financeCategory, 2, 1);

        recordFinBtn = new Button();
        recordFinBtn.getStyleClass().add("fin-btn-record");
        recordFinBtn.setPrefWidth(400);
        recordFinBtn.setOnAction(e -> handleRecord());

        section.getChildren().addAll(t, toggle, grid, recordFinBtn);
        return section;
    }

    private HBox createDonutsRow() {
        HBox h = new HBox(25);
        h.setAlignment(Pos.CENTER);

        VBox d1 = createChartContainer(LanguageManager.get("expense.breakdown"), donutChartExp = new PieChart());
        VBox d2 = createChartContainer(LanguageManager.get("income.source"), donutChartInc = new PieChart());

        HBox.setHgrow(d1, Priority.ALWAYS);
        HBox.setHgrow(d2, Priority.ALWAYS);

        h.getChildren().addAll(d1, d2);
        return h;
    }

    private VBox createLineChartSection() {
        VBox v = new VBox(15);
        v.getStyleClass().add("fin-chart-card");

        Label l = new Label(LanguageManager.get("financial.trend"));
        l.getStyleClass().add("fin-section-title");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(LanguageManager.get("date"));
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(LanguageManager.get("amount"));

        lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setPrefHeight(350);
        lineChart.getStyleClass().add("fin-line-chart");

        v.getChildren().addAll(l, lineChart);
        return v;
    }

    private VBox createHistorySection() {
        VBox v = new VBox(15);
        v.getStyleClass().add("fin-table-section");

        Label l = new Label(LanguageManager.get("transaction.history"));
        l.getStyleClass().add("fin-section-title");

        table = new TableView<>();
        table.getStyleClass().add("fin-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(400);

        TableColumn<TransactionData, String> colDate = new TableColumn<>(LanguageManager.get("date"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<TransactionData, String> colType = new TableColumn<>(LanguageManager.get("category"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    String s = item;
                    if (s.equals("Thu")) s = LanguageManager.get("expense");
                    else if (s.equals("Chi")) s = LanguageManager.get("income");
                    setText(s);
                }
            }
        });

        TableColumn<TransactionData, String> colName = new TableColumn<>(LanguageManager.get("content"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<TransactionData, String> colCat = new TableColumn<>(LanguageManager.get("category"));
        colCat.setCellValueFactory(new PropertyValueFactory<>("category"));
        colCat.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    String s = item;
                    if (s.equals("Tiền chợ")) s = LanguageManager.get("grocery");
                    else if (s.equals("Tiền học")) s = LanguageManager.get("tuition");
                    else if (s.equals("Điện nước")) s = LanguageManager.get("utility");
                    else if (s.equals("Giải trí")) s = LanguageManager.get("entertainment");
                    else if (s.equals("Sắm sửa")) s = LanguageManager.get("shopping.chore");
                    else if (s.equals("Lương")) s = LanguageManager.get("salary");
                    else if (s.equals("Thưởng")) s = LanguageManager.get("bonus");
                    else if (s.equals("Kinh doanh")) s = LanguageManager.get("business");
                    else if (s.equals("Quà tặng")) s = LanguageManager.get("gift");
                    else if (s.equals("Khác")) s = LanguageManager.get("other");
                    setText(s);
                }
            }
        });

        TableColumn<TransactionData, String> colAmount = new TableColumn<>(LanguageManager.get("amount"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("formattedAmount"));

        table.getColumns().addAll(colDate, colType, colName, colCat, colAmount);
        table.setItems(filteredData);

        v.getChildren().addAll(l, table);
        return v;
    }

    private VBox createChartContainer(String title, PieChart chart) {
        VBox v = new VBox(10);
        v.getStyleClass().add("fin-chart-card");
        Label l = new Label(title);
        l.getStyleClass().add("fin-section-title");

        chart.setLabelsVisible(true);
        chart.setLegendSide(Side.BOTTOM);
        chart.setPrefHeight(350);

        v.getChildren().addAll(l, chart);
        return v;
    }

    private void setTransactionType(String type) {
        this.currentFinType = type;
        categoryMap.clear();
        List<String> catNames = new ArrayList<>();
        if (type.equals("expense")) {
            categoryMap.put("Tiền chợ", 13); categoryMap.put("Tiền học", 14);
            categoryMap.put("Điện nước", 15); categoryMap.put("Giải trí", 16);
            categoryMap.put("Sắm sửa", 3); categoryMap.put("Khác", 28);
            finNameLabel.setText(LanguageManager.get("expense.detail"));
            recordFinBtn.setText(LanguageManager.get("log.expense"));
            typeExpBtn.getStyleClass().add("active");
            typeIncBtn.getStyleClass().remove("active");
        } else {
            categoryMap.put("Lương", 9); categoryMap.put("Thưởng", 10);
            categoryMap.put("Kinh doanh", 11); categoryMap.put("Quà tặng", 12);
            categoryMap.put("Khác", 28);
            finNameLabel.setText(LanguageManager.get("income.source"));
            recordFinBtn.setText(LanguageManager.get("log.income"));
            typeIncBtn.getStyleClass().add("active");
            typeExpBtn.getStyleClass().remove("active");
        }
        catNames.addAll(categoryMap.keySet());
        financeCategory.setItems(FXCollections.observableArrayList(catNames));
        if (!catNames.isEmpty()) financeCategory.getSelectionModel().selectFirst();
    }

    private void handleRecord() {
        String name = financeName.getText();
        String amountStr = financeAmount.getText();
        String catName = financeCategory.getValue();
        if (name.isEmpty() || amountStr.isEmpty() || catName == null) return;
        try {
            long amt = Long.parseLong(amountStr);
            int tagId = categoryMap.getOrDefault(catName, 28);
            Balances bal = balancesDAO.selectByHouseId(currentUser.getHouseId());
            if (bal == null) {
                bal = new Balances();
                bal.setHouseId(currentUser.getHouseId());
                bal.setAmount(BigDecimal.ZERO);
                balancesDAO.insert(bal);
                bal = balancesDAO.selectByHouseId(currentUser.getHouseId());
            }
            Ledgers ledger = new Ledgers();
            ledger.setBalanceId(bal.getBalanceId());
            ledger.setLedgerName(name);
            ledger.setTagId(tagId);
            ledger.setAmount(new BigDecimal(amt));
            if (financeService.recordTransaction(ledger, currentFinType)) {
                financeName.clear();
                financeAmount.clear();
                refreshUI();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void refreshUI() {
        masterData.clear();
        List<Ledgers> history = financeService.getRecentHistory(currentUser.getHouseId());
        List<Tags> allTags = tagsDAO.selectAll();
        for (Ledgers l : history) {
            String tagName = allTags.stream().filter(t -> t.getTagId() == l.getTagId()).map(Tags::getTagName).findFirst().orElse("Khác");
            String type = l.getAmount().compareTo(BigDecimal.ZERO) > 0 ? "Thu" : "Chi";
            long amount = l.getAmount().abs().longValue();
            String date = l.getTime() != null ? l.getTime().toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "";
            masterData.add(new TransactionData(l.getLedgerId(), date, l.getLedgerName(), tagName, amount, type));
        }
        headerBudget.setText(String.format("%,d", financeService.getCurrentBudget(currentUser.getHouseId()).longValue()) + " VND");
        updateCharts();
    }

    private void updateCharts() {
        ObservableList<PieChart.Data> expData = FXCollections.observableArrayList();
        financeService.getExpenseStructure(currentUser.getHouseId()).forEach((k, v) -> {
            String s = k;
            if (s.equals("Tiền chợ")) s = LanguageManager.get("grocery");
            else if (s.equals("Tiền học")) s = LanguageManager.get("tuition");
            else if (s.equals("Điện nước")) s = LanguageManager.get("utility");
            else if (s.equals("Giải trí")) s = LanguageManager.get("entertainment");
            else if (s.equals("Sắm sửa")) s = LanguageManager.get("shopping.chore");
            else if (s.equals("Khác")) s = LanguageManager.get("other");
            expData.add(new PieChart.Data(s, v.doubleValue()));
        });
        donutChartExp.setData(expData);

        ObservableList<PieChart.Data> incData = FXCollections.observableArrayList();
        financeService.getIncomeStructure(currentUser.getHouseId()).forEach((k, v) -> {
            String s = k;
            if (s.equals("Lương")) s = LanguageManager.get("salary");
            else if (s.equals("Thưởng")) s = LanguageManager.get("bonus");
            else if (s.equals("Kinh doanh")) s = LanguageManager.get("business");
            else if (s.equals("Quà tặng")) s = LanguageManager.get("gift");
            else if (s.equals("Khác")) s = LanguageManager.get("other");
            incData.add(new PieChart.Data(s, v.doubleValue()));
        });
        donutChartInc.setData(incData);

        lineChart.getData().clear();
        XYChart.Series<String, Number> sInc = new XYChart.Series<>(); sInc.setName(LanguageManager.get("income"));
        XYChart.Series<String, Number> sExp = new XYChart.Series<>(); sExp.setName(LanguageManager.get("expense"));
        Map<String, Long> incByDate = new LinkedHashMap<>();
        Map<String, Long> expByDate = new LinkedHashMap<>();
        List<TransactionData> chartDataList = new ArrayList<>(masterData);
        Collections.reverse(chartDataList);
        for (TransactionData t : chartDataList) {
            if (t.getType().equals("Thu")) incByDate.put(t.getDate(), incByDate.getOrDefault(t.getDate(), 0L) + t.getAmount());
            else expByDate.put(t.getDate(), expByDate.getOrDefault(t.getDate(), 0L) + t.getAmount());
        }
        incByDate.forEach((k, v) -> sInc.getData().add(new XYChart.Data<>(k, v)));
        expByDate.forEach((k, v) -> sExp.getData().add(new XYChart.Data<>(k, v)));
        lineChart.getData().addAll(sInc, sExp);
    }

    private void displayModal(VBox content) { modalOverlay.getChildren().setAll(content); modalOverlay.setVisible(true); }
    private void hideModal() { modalOverlay.setVisible(false); }

    public static class TransactionData {
        long id; String date, name, category, type; long amount;
        public TransactionData(long id, String d, String n, String c, long a, String t) {
            this.id = id; this.date = d; this.name = n; this.category = c; this.amount = a; this.type = t;
        }
        public String getDate() { return date; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public String getType() { return type; }
        public long getAmount() { return amount; }
        public String getFormattedAmount() { return String.format("%,d", amount); }
    }
}