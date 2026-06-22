package views;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.util.Duration;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import models.Users;
import models.Notes;
import services.DashboardService;
import services.LanguageManager;
import services.UserService;
import dao.UsersDAO;

public class Dashboard extends StackPane {

    private VBox notesContainer;
    private StackPane modalOverlay;
    private VBox noteModalCard;
    private DatePicker datePicker;

    private Label totalMembersVal;
    private Label atHomeVal;
    private Label pendingTasksVal;
    private Label expenseVal;

    private Users currentUser;
    private DashboardService dashboardService;
    private UserService userService;
    private UsersDAO usersDAO;

    private final Map<String, Integer> tagMap = Map.of(
            "CHUNG", 23,
            "AM_THUC", 24,
            "BAO_TRI", 25,
            "GIAI_TRI", 26,
            "KHAN_CAP", 27
    );

    private final Map<Integer, String> cssMap = Map.of(
            23, "general",
            24, "food",
            25, "repair",
            26, "entertainment",
            27, "urgent"
    );

    public Dashboard(Users currentUser) {
        this.currentUser = currentUser;
        this.dashboardService = new DashboardService();
        this.userService = new UserService();
        this.usersDAO = new UsersDAO();

        this.getStyleClass().add("dashboard-root");

        ScrollPane mainScroll = new ScrollPane();
        mainScroll.setFitToWidth(true);
        mainScroll.getStyleClass().add("transparent-scroll");

        VBox root = new VBox(30);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("main-container");

        VBox alertsBox = createSystemAlerts();
        GridPane statsGrid = createStatsGrid();
        VBox newsSection = createNewsSection();
        VBox.setVgrow(newsSection, Priority.ALWAYS);

        if (alertsBox != null) {
            root.getChildren().addAll(alertsBox, statsGrid, newsSection);
        } else {
            root.getChildren().addAll(statsGrid, newsSection);
        }

        mainScroll.setContent(root);
        createNoteModalSystem();

        this.getChildren().addAll(mainScroll, modalOverlay);

        try {
            this.getStylesheets().add(getClass().getResource("/views/dashboard.css").toExternalForm());
        } catch (Exception e) { }

        refreshDashboardData();
    }

    private VBox createSystemAlerts() {
        List<String> alerts = dashboardService.getSystemAlerts(currentUser.getHouseId());
        if (alerts.isEmpty()) return null;

        VBox alertsBox = new VBox(10);
        alertsBox.getStyleClass().add("alerts-container");
        Label title = new Label(LanguageManager.get("system.alert"));
        title.getStyleClass().add("alerts-title");
        alertsBox.getChildren().add(title);

        for (String msg : alerts) {
            Label l = new Label("• " + msg);
            l.getStyleClass().add("alert-item");
            alertsBox.getChildren().add(l);
        }
        return alertsBox;
    }

    private void refreshDashboardData() {
        totalMembersVal.setText(String.valueOf(dashboardService.getTotalFamilyMembers(currentUser.getHouseId())));
        atHomeVal.setText(String.valueOf(dashboardService.getAtHomeCount(currentUser.getHouseId())));
        pendingTasksVal.setText(String.valueOf(dashboardService.getPendingChoresCount(currentUser.getHouseId())));
        BigDecimal todayExp = dashboardService.getTodayExpense(currentUser.getHouseId());
        expenseVal.setText(String.format("%,d VND", todayExp.longValue()));
        loadNotesFromDB();
    }

    private void loadNotesFromDB() {
        notesContainer.getChildren().clear();
        LocalDate selectedDate = datePicker.getValue();
        List<Notes> dailyNotes = dashboardService.getNotesByDate(currentUser.getHouseId(), selectedDate);

        if (dailyNotes.isEmpty()) {
            Label empty = new Label(LanguageManager.get("no.updates"));
            empty.getStyleClass().add("empty-label");
            notesContainer.getChildren().add(empty);
            return;
        }

        for (Notes n : dailyNotes) {
            Users sender = usersDAO.selectById(n.getUserId());
            if (sender == null) continue;

            String typeName = "CHUNG";
            for (Map.Entry<String, Integer> entry : tagMap.entrySet()) {
                if (entry.getValue() == n.getTagId()) {
                    typeName = entry.getKey();
                    break;
                }
            }

            String cssClass = cssMap.getOrDefault(n.getTagId(), "general");
            String time = n.getSendAt().toLocalDateTime().format(DateTimeFormatter.ofPattern("HH:mm"));

            String localizedTypeName = typeName;
            if (typeName.equals("CHUNG")) localizedTypeName = LanguageManager.get("general");
            else if (typeName.equals("AM_THUC")) localizedTypeName = LanguageManager.get("food");
            else if (typeName.equals("BAO_TRI")) localizedTypeName = LanguageManager.get("repair");
            else if (typeName.equals("GIAI_TRI")) localizedTypeName = LanguageManager.get("entertainment");
            else if (typeName.equals("KHAN_CAP")) localizedTypeName = LanguageManager.get("urgent");

            addNoteItem(sender.getAvatar(), sender.getFullName(), localizedTypeName, cssClass, n.getNoteContent(), time);
        }
    }

    private void createNoteModalSystem() {
        modalOverlay = new StackPane();
        modalOverlay.getStyleClass().add("modal-overlay");
        modalOverlay.setVisible(false);

        noteModalCard = new VBox(25);
        noteModalCard.getStyleClass().add("note-modal-card");
        noteModalCard.setMaxSize(450, 450);
        noteModalCard.setAlignment(Pos.TOP_LEFT);

        HBox mHeader = new HBox();
        mHeader.setAlignment(Pos.CENTER_LEFT);

        Label mTitle = new Label(LanguageManager.get("new.post"));
        mTitle.getStyleClass().add("modal-header-title");

        Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);

        Button btnClose = new Button("✕");
        btnClose.getStyleClass().add("btn-close-modal");
        btnClose.setOnAction(e -> hideModal());

        mHeader.getChildren().addAll(mTitle, s, btnClose);

        VBox typeContainer = new VBox(8);
        Label lblType = new Label(LanguageManager.get("topic"));
        lblType.getStyleClass().add("modal-field-label");

        ComboBox<String> comboType = new ComboBox<>();
        comboType.getItems().addAll("CHUNG", "AM_THUC", "BAO_TRI", "GIAI_TRI", "KHAN_CAP");
        comboType.setValue("CHUNG");
        comboType.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String key) {
                if (key == null) return "";
                if (key.equals("CHUNG")) return LanguageManager.get("general");
                if (key.equals("AM_THUC")) return LanguageManager.get("food");
                if (key.equals("BAO_TRI")) return LanguageManager.get("repair");
                if (key.equals("GIAI_TRI")) return LanguageManager.get("entertainment");
                if (key.equals("KHAN_CAP")) return LanguageManager.get("urgent");
                return key;
            }

            @Override
            public String fromString(String string) {
                return null;
            }
        });
        comboType.setMaxWidth(Double.MAX_VALUE);
        comboType.getStyleClass().add("modal-combo");
        typeContainer.getChildren().addAll(lblType, comboType);

        VBox contentContainer = new VBox(8);
        Label lblContent = new Label(LanguageManager.get("content"));
        lblContent.getStyleClass().add("modal-field-label");

        TextArea txtArea = new TextArea();
        txtArea.setPromptText(LanguageManager.get("share"));
        txtArea.getStyleClass().add("modal-textarea");
        txtArea.setWrapText(true);
        contentContainer.getChildren().addAll(lblContent, txtArea);

        Button btnSubmit = new Button(LanguageManager.get("confirm"));
        btnSubmit.getStyleClass().add("btn-submit-note-pastel");
        btnSubmit.setMaxWidth(Double.MAX_VALUE);
        btnSubmit.setOnAction(e -> {
            String content = txtArea.getText().trim();
            if (!content.isEmpty()) {
                Notes newNote = new Notes();
                newNote.setUserId(currentUser.getUserId());
                newNote.setTagId(tagMap.getOrDefault(comboType.getValue(), 23));
                newNote.setNoteContent(content);
                newNote.setDescription("");

                if(dashboardService.postNote(newNote)) {
                    datePicker.setValue(LocalDate.now());
                    loadNotesFromDB();
                    txtArea.clear();
                    hideModal();
                }
            }
        });

        noteModalCard.getChildren().addAll(mHeader, typeContainer, contentContainer, btnSubmit);
        modalOverlay.getChildren().add(noteModalCard);
    }

    private void showModal() {
        modalOverlay.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(200), modalOverlay);
        ft.setFromValue(0); ft.setToValue(1);
        ScaleTransition st = new ScaleTransition(Duration.millis(250), noteModalCard);
        st.setFromX(0.85); st.setFromY(0.85); st.setToX(1); st.setToY(1);
        ft.play(); st.play();
    }

    private void hideModal() {
        modalOverlay.setVisible(false);
    }

    private VBox createNewsSection() {
        VBox section = new VBox(20);
        section.getStyleClass().add("news-section");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(LanguageManager.get("today.activity"));
        title.getStyleClass().add("section-title");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnAdd = new Button(LanguageManager.get("post"));
        btnAdd.getStyleClass().add("btn-add-note");
        btnAdd.setOnAction(e -> showModal());
        header.getChildren().addAll(title, spacer, btnAdd);

        HBox filterBar = new HBox(15);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        Label dateLbl = new Label(LanguageManager.get("date"));
        dateLbl.getStyleClass().add("date-picker-label");

        datePicker = new DatePicker(LocalDate.now());
        datePicker.getStyleClass().add("custom-datepicker");
        datePicker.setEditable(false);
        datePicker.setOnAction(e -> loadNotesFromDB());

        filterBar.getChildren().addAll(dateLbl, datePicker);

        notesContainer = new VBox(15);
        notesContainer.getStyleClass().add("notes-list-container");

        section.getChildren().addAll(header, filterBar, notesContainer);
        return section;
    }

    private void addNoteItem(String avatarIcon, String user, String type, String cssClass, String content, String time) {
        HBox item = new HBox(15);
        item.getStyleClass().add("note-item");
        item.setAlignment(Pos.TOP_LEFT);

        StackPane avatar = new StackPane();
        avatar.getStyleClass().add("note-avatar-frame");
        if (avatarIcon != null && avatarIcon.startsWith("file:")) {
            try {
                Circle clip = new Circle(20);
                clip.setFill(new ImagePattern(new Image(avatarIcon)));
                avatar.getChildren().add(clip);
            } catch (Exception ex) { avatar.getChildren().add(new Text("👨")); }
        } else {
            Text t = new Text(avatarIcon != null && !avatarIcon.isEmpty() ? avatarIcon : "👨");
            t.getStyleClass().add("note-avatar-text");
            avatar.getChildren().add(t);
        }

        VBox info = new VBox(5);
        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Label u = new Label(user); u.getStyleClass().add("note-user-name");

        Label t = new Label(type);
        t.getStyleClass().add("note-tag-" + cssClass);

        Label tm = new Label(time); tm.getStyleClass().add("note-time");
        top.getChildren().addAll(u, t, tm);

        Label msg = new Label(content);
        msg.setWrapText(true);
        msg.getStyleClass().add("note-content-text");

        info.getChildren().addAll(top, msg);
        item.getChildren().addAll(avatar, info);
        notesContainer.getChildren().add(item);
    }

    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.add(createStatCard(LanguageManager.get("member"), "👥", totalMembersVal = new Label("0"), LanguageManager.get("people"), "blue"), 0, 0);
        grid.add(createStatCard(LanguageManager.get("at.home"), "🏠", atHomeVal = new Label("0"), LanguageManager.get("people"), "green"), 1, 0);
        grid.add(createStatCard(LanguageManager.get("pending.task"), "👜", pendingTasksVal = new Label("0"), LanguageManager.get("task"), "orange"), 2, 0);
        grid.add(createStatCard(LanguageManager.get("today.expense"), "💸", expenseVal = new Label("0"), "", "red"), 3, 0);

        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            grid.getColumnConstraints().add(col);
        }
        return grid;
    }

    private VBox createStatCard(String title, String icon, Label valueLabel, String sub, String colorType) {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("stat-card", "stat-card-" + colorType);

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Text iconTxt = new Text(icon);
        iconTxt.getStyleClass().add("stat-icon");
        Label tLabel = new Label(title);
        tLabel.getStyleClass().add("stat-title");
        top.getChildren().addAll(iconTxt, tLabel);

        HBox bot = new HBox(5);
        bot.setAlignment(Pos.BOTTOM_LEFT);
        valueLabel.getStyleClass().add("stat-value");
        Label subLabel = new Label(sub);
        subLabel.getStyleClass().add("stat-sub");
        bot.getChildren().addAll(valueLabel, subLabel);

        card.getChildren().addAll(top, bot);
        return card;
    }
}