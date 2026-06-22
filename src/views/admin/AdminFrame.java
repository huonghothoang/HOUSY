package views.admin;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.util.Duration;
import models.Users;
import services.LanguageManager;
import views.Dashboard;
import views.Settings;
import views.admin.Member;
import views.admin.Chores;
import views.admin.Finance;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminFrame extends Application {

    private BorderPane mainLayout;
    private StackPane contentArea;
    private Label currentTabTitle;
    private VBox navContainer;
    private Label timeLabel;
    private Label greetingLabel;
    private StackPane logoutModal;
    private Users currentUser;

    public AdminFrame(Users user) {
        this.currentUser = user;
    }

    public AdminFrame() {
        this.currentUser = new Users();
        this.currentUser.setFullName(LanguageManager.get("owner"));
    }

    @Override
    public void start(Stage stage) {
        StackPane rootStack = new StackPane();
        rootStack.getStyleClass().add("root-stack");

        mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("main-layout");

        currentTabTitle = new Label("");
        currentTabTitle.getStyleClass().add("tab-title");

        VBox sidebar = createSidebar(stage);
        mainLayout.setLeft(sidebar);

        VBox rightSide = new VBox();
        rightSide.getStyleClass().add("right-content");
        HBox.setHgrow(rightSide, Priority.ALWAYS);

        HBox header = createHeader(stage);

        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        showDashboard();

        rightSide.getChildren().addAll(header, contentArea);
        mainLayout.setCenter(rightSide);

        createLogoutModal(stage);
        rootStack.getChildren().addAll(mainLayout, logoutModal);

        Scene scene = new Scene(rootStack, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/views/admin/admin.css").toExternalForm());

        stage.setTitle(LanguageManager.get("housy") + " - " + LanguageManager.get("owner.title"));
        stage.setScene(scene);
        stage.show();
    }

    private void showDashboard() {
        contentArea.getChildren().clear();
        Dashboard ds = new Dashboard(currentUser);
        contentArea.getChildren().add(ds);
    }

    private void createLogoutModal(Stage stage) {
        logoutModal = new StackPane();
        logoutModal.setVisible(false);
        logoutModal.getStyleClass().add("modal-overlay");

        VBox modalCard = new VBox(15);
        modalCard.getStyleClass().add("modal-card-logout");
        modalCard.setAlignment(Pos.CENTER);
        modalCard.setMaxSize(320, 220);

        Text icon = new Text("🚪");
        icon.getStyleClass().add("modal-icon-logout");

        Label title = new Label(LanguageManager.get("signout?"));
        title.getStyleClass().add("modal-title-logout");

        HBox actions = new HBox(12);
        actions.setAlignment(Pos.CENTER);

        Button btnCancel = new Button(LanguageManager.get("cancel"));
        btnCancel.getStyleClass().add("btn-logout-cancel");
        btnCancel.setOnAction(e -> hideLogoutModal());

        Button btnConfirm = new Button(LanguageManager.get("confirm"));
        btnConfirm.getStyleClass().add("btn-logout-confirm");
        btnConfirm.setOnAction(e -> {
            try {
                new views.Login().start(new Stage());
                stage.close();
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        actions.getChildren().addAll(btnCancel, btnConfirm);
        modalCard.getChildren().addAll(icon, title, actions);
        logoutModal.getChildren().add(modalCard);
    }

    private void showLogoutModal() {
        logoutModal.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(250), logoutModal);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private void hideLogoutModal() {
        FadeTransition ft = new FadeTransition(Duration.millis(250), logoutModal);
        ft.setFromValue(1);
        ft.setToValue(0);
        ft.setOnFinished(e -> logoutModal.setVisible(false));
        ft.play();
    }

    private HBox createHeader(Stage stage) {
        HBox h = new HBox();
        h.getStyleClass().add("header-bar");
        h.setAlignment(Pos.CENTER_LEFT);
        h.setPadding(new Insets(20, 30, 10, 10));

        VBox titleBox = new VBox(5);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        greetingLabel = new Label();
        greetingLabel.getStyleClass().add("greeting-label");
        updateGreeting(currentUser.getFullName());

        titleBox.getChildren().addAll(currentTabTitle, greetingLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox langBox = new HBox(5);
        langBox.setAlignment(Pos.CENTER);

        Button btnVi = new Button("VI");
        btnVi.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");
        Button btnEn = new Button("EN");
        btnEn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");

        String currentLang = LanguageManager.get("cancel").equals("Hủy") ? "vi" : "en";
        if (currentLang.equals("vi")) {
            btnVi.getStyleClass().add("btn-nav-active");
            btnEn.getStyleClass().add("btn-nav");
        } else {
            btnEn.getStyleClass().add("btn-nav-active");
            btnVi.getStyleClass().add("btn-nav");
        }

        btnVi.setOnAction(e -> {
            LanguageManager.setLanguage("vi");
            btnVi.getStyleClass().removeAll("btn-nav");
            btnVi.getStyleClass().add("btn-nav-active");
            btnEn.getStyleClass().removeAll("btn-nav-active");
            btnEn.getStyleClass().add("btn-nav");
        });

        btnEn.setOnAction(e -> {
            LanguageManager.setLanguage("en");
            btnEn.getStyleClass().removeAll("btn-nav");
            btnEn.getStyleClass().add("btn-nav-active");
            btnVi.getStyleClass().removeAll("btn-nav-active");
            btnVi.getStyleClass().add("btn-nav");
        });

        Button btnReload = new Button("🔄");
        btnReload.setStyle("-fx-font-size: 11px; -fx-padding: 4px 6px;");
        btnReload.getStyleClass().add("btn-nav");
        btnReload.setOnAction(e -> {
            try {
                this.start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        langBox.getChildren().addAll(btnVi, btnEn, btnReload);

        VBox timeBox = new VBox(2);
        timeBox.getStyleClass().add("time-container");
        timeBox.setAlignment(Pos.CENTER);
        timeLabel = new Label();
        timeLabel.getStyleClass().add("time-label");
        Label dateLabel = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, dd/MM")));
        dateLabel.getStyleClass().add("date-label");
        startClock();

        timeBox.getChildren().addAll(timeLabel, dateLabel);
        h.getChildren().addAll(titleBox, spacer, langBox, timeBox);
        return h;
    }

    private void updateGreeting(String name) {
        int hour = LocalDateTime.now().getHour();
        String wish = (hour < 12) ? LanguageManager.get("morning") : (hour < 18) ? LanguageManager.get("afternoon") : LanguageManager.get("evening");
        greetingLabel.setText(wish + name);
    }

    private void startClock() {
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            if (timeLabel != null) {
                timeLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            }
        }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    private VBox createSidebar(Stage stage) {
        VBox sb = new VBox(15);
        sb.getStyleClass().add("sidebar");
        sb.setPrefWidth(280);

        VBox logoBox = new VBox(5);
        logoBox.setAlignment(Pos.CENTER);
        logoBox.setPadding(new Insets(40, 0, 40, 0));
        Text logo = new Text(LanguageManager.get("housy"));
        logo.getStyleClass().add("logo-text");
        Label subLogo = new Label(LanguageManager.get("owner.title"));
        subLogo.getStyleClass().add("logo-subtext");
        logoBox.getChildren().addAll(logo, subLogo);

        navContainer = new VBox(10);
        navContainer.setPadding(new Insets(0, 15, 0, 15));

        String[] menuItems = {LanguageManager.get("dashboard"), LanguageManager.get("member"), LanguageManager.get("chores"), LanguageManager.get("assets"), LanguageManager.get("finance")};
        String[] menuKeys = {"menu.dashboard", "menu.members", "menu.chores", "menu.assets", "menu.finance"};

        for (int i = 0; i < menuItems.length; i++) {
            Button btn = createNavBtn(menuItems[i], i == 0, false);
            btn.setUserData(menuKeys[i]);
            navContainer.getChildren().add(btn);
            if (i == 0) currentTabTitle.setText(menuItems[i]);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox bottom = new VBox(15);
        bottom.setPadding(new Insets(20, 15, 30, 15));
        Button btnSetting = createNavBtn(LanguageManager.get("settings"), false, true);
        btnSetting.setUserData("menu.settings");

        Button btnLogout = new Button(LanguageManager.get("signout"));
        btnLogout.getStyleClass().add("btn-logout");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setOnAction(e -> showLogoutModal());

        bottom.getChildren().addAll(btnSetting, btnLogout);
        sb.getChildren().addAll(logoBox, navContainer, spacer, bottom);
        return sb;
    }

    private Button createNavBtn(String text, boolean active, boolean isSpecial) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.getStyleClass().add(isSpecial ? "btn-special" : (active ? "btn-nav-active" : "btn-nav"));

        b.setOnAction(e -> {
            if (!isSpecial) {
                navContainer.getChildren().forEach(n -> {
                    if (n instanceof Button) {
                        n.getStyleClass().removeAll("btn-nav-active");
                        n.getStyleClass().add("btn-nav");
                    }
                });
                b.getStyleClass().removeAll("btn-nav");
                b.getStyleClass().add("btn-nav-active");
            }

            currentTabTitle.setText(text);

            String key = (String) b.getUserData();
            if (key == null) return;

            contentArea.getChildren().clear();
            if (key.equals("menu.dashboard")) contentArea.getChildren().add(new Dashboard(currentUser));
            else if (key.equals("menu.members")) contentArea.getChildren().add(new Member(currentUser));
            else if (key.equals("menu.chores")) contentArea.getChildren().add(new Chores(currentUser));
            else if (key.equals("menu.assets")) contentArea.getChildren().add(new Assets(currentUser));
            else if (key.equals("menu.finance")) contentArea.getChildren().add(new Finance(currentUser));
            else if (key.equals("menu.settings")) contentArea.getChildren().add(new Settings(currentUser));
        });
        return b;
    }

    public static void main(String[] args) { launch(args); }
}