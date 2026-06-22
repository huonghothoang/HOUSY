package views;

import dao.HouseDAO;
import dao.UsersDAO;
import models.Houses;
import models.Users;
import services.AuthService;
import services.HouseService;
import services.LanguageManager;
import views.admin.AdminFrame;
import views.member.MemberFrame;

import javafx.animation.*;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Login extends Application {
    private AuthService auth = new AuthService();
    private HouseService houseService = new HouseService();
    private Users tempU = new Users();
    private String mode = "";

    private StackPane root, modalOverlay;
    private VBox loginV, step1V, step2V, createV, joinV, currentV;
    private Label mTitle, mMsg;

    @Override
    public void start(Stage stage) {
        root = new StackPane();
        root.setId("mainRoot");

        HBox card = new HBox();
        card.getStyleClass().add("auth-card");
        card.setMaxSize(1000, 600);

        VBox left = new VBox(40);
        left.getStyleClass().add("brand-side");
        left.setPadding(new Insets(60));
        HBox.setHgrow(left, Priority.ALWAYS);

        Text logo = new Text(LanguageManager.get("housy"));
        logo.getStyleClass().add("brand-logo-text");

        Label head = new Label(LanguageManager.get("manage.your.home"));
        head.getStyleClass().add("brand-head");
        head.setWrapText(true);

        HBox nav = new HBox(20);
        Button bL = btnStyle(LanguageManager.get("signin"), "btn-nav-blue"); bL.setOnAction(e -> switchV(loginV));
        Button bR = btnStyle(LanguageManager.get("signup"), "btn-nav-dark"); bR.setOnAction(e -> switchV(step1V));
        nav.getChildren().addAll(bL, bR);

        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        HBox langBox = new HBox(8);
        langBox.setAlignment(Pos.CENTER_LEFT);

        Button btnVi = new Button("VI");
        btnVi.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px;");
        Button btnEn = new Button("EN");
        btnEn.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px;");

        String currentLang = LanguageManager.get("signin").equals("Đăng nhập") ? "vi" : "en";
        if (currentLang.equals("vi")) {
            btnVi.getStyleClass().add("btn-nav-blue");
            btnEn.getStyleClass().add("btn-nav-dark");
        } else {
            btnEn.getStyleClass().add("btn-nav-blue");
            btnVi.getStyleClass().add("btn-nav-dark");
        }

        btnVi.setOnAction(e -> {
            LanguageManager.setLanguage("vi");
            btnVi.getStyleClass().removeAll("btn-nav-dark");
            btnVi.getStyleClass().add("btn-nav-blue");
            btnEn.getStyleClass().removeAll("btn-nav-blue");
            btnEn.getStyleClass().add("btn-nav-dark");
        });

        btnEn.setOnAction(e -> {
            LanguageManager.setLanguage("en");
            btnEn.getStyleClass().removeAll("btn-nav-dark");
            btnEn.getStyleClass().add("btn-nav-blue");
            btnVi.getStyleClass().removeAll("btn-nav-blue");
            btnVi.getStyleClass().add("btn-nav-dark");
        });

        Button btnReload = new Button("🔄");
        btnReload.setStyle("-fx-font-size: 11px; -fx-padding: 5px 8px;");
        btnReload.getStyleClass().add("btn-nav-dark");
        btnReload.setOnAction(e -> {
            try {
                this.start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        langBox.getChildren().addAll(btnVi, btnEn, btnReload);

        left.getChildren().addAll(logo, head, nav, bottomSpacer, langBox);

        StackPane right = new StackPane();
        right.getStyleClass().add("form-side");
        right.setPrefWidth(350);
        right.setMinWidth(350);
        right.setPadding(new Insets(45));
        initForms(stage);
        right.getChildren().addAll(loginV, step1V, step2V, createV, joinV);

        card.getChildren().addAll(left, right);
        createModal();
        root.getChildren().addAll(card, modalOverlay);

        Scene scene = new Scene(root, 1100, 700);
        try {
            scene.getStylesheets().add(getClass().getResource("/views/login.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("CSS Not Found!");
        }

        stage.setScene(scene);
        stage.setTitle(LanguageManager.get("housy"));
        stage.setResizable(true);
        stage.show();
    }

    private void initForms(Stage stage) {
        loginV = vBox(LanguageManager.get("signin"));
        TextField uL = inp(LanguageManager.get("username"));
        PasswordField pL = pass(LanguageManager.get("password"));
        Button doL = actionBtn(LanguageManager.get("continue"), "btn-submit");
        doL.setOnAction(e -> {
            if(uL.getText().isBlank() || pL.getText().isBlank()) {
                showM(LanguageManager.get("error"), LanguageManager.get("fill.all.field"));
                return;
            }
            Users u = auth.login(uL.getText().trim(), pL.getText());
            if(u != null) {
                try {
                    if (u.getRoleId() == 1) {
                        AdminFrame adminFrame = new AdminFrame(u);
                        adminFrame.start(new Stage());
                    } else {
                        MemberFrame memberFrame = new MemberFrame(u);
                        memberFrame.start(new Stage());
                    }
                    stage.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    showM(LanguageManager.get("connection.error"), LanguageManager.get("system.unavailable"));
                }
            }
            else showM(LanguageManager.get("signin.failed"), LanguageManager.get("incorrect.info"));
        });
        loginV.getChildren().addAll(uL, pL, doL);

        step1V = vBox(LanguageManager.get("create.join"));
        Button cb = choice(LanguageManager.get("create.new.home"));
        cb.setOnAction(e -> { mode="create"; switchV(step2V); });
        Button jb = choice(LanguageManager.get("enter.invite.code"));
        jb.setOnAction(e -> { mode="join"; switchV(step2V); });
        step1V.getChildren().addAll(cb, jb);

        step2V = vBox(LanguageManager.get("create.account"));
        TextField rU = inp(LanguageManager.get("username"));
        TextField rF = inp(LanguageManager.get("full.name"));
        PasswordField rP = pass(LanguageManager.get("password"));
        Button toNext = actionBtn(LanguageManager.get("continue"), "btn-submit");
        toNext.setOnAction(e -> {
            String user = rU.getText().trim();
            if(user.length() < 4 || rF.getText().isBlank() || rP.getText().length() < 3) {
                showM(LanguageManager.get("security"), LanguageManager.get("username.valid"));
                return;
            }
            if(auth.isUsernameTaken(user)) {
                showM(LanguageManager.get("duplicate.error"), LanguageManager.get("username.taken"));
                return;
            }
            tempU.setUsername(user);
            tempU.setFullName(rF.getText().trim());
            tempU.setPassword(rP.getText());
            tempU.setTagId(11);
            switchV(mode.equals("create") ? createV : joinV);
        });
        step2V.getChildren().addAll(rU, rF, rP, toNext);

        createV = vBox(LanguageManager.get("create.new.home"));
        TextField nN = inp(LanguageManager.get("home.name"));
        TextField nC = inp(LanguageManager.get("custom.invite.code"));
        Button doC = actionBtn(LanguageManager.get("done"), "btn-submit");
        doC.setOnAction(e -> {
            String code = nC.getText().trim().toUpperCase();
            if(nN.getText().isBlank() || code.length() < 6) {
                showM(LanguageManager.get("security"), LanguageManager.get("home.valid"));
                return;
            }
            Houses h = new Houses();
            h.setHouseName(nN.getText().trim());
            h.setInviteCode(code);
            if(houseService.createNewHouse(h, tempU)) {
                showM(LanguageManager.get("success"), LanguageManager.get("home.created") + h.getHouseName() + "!");
                switchV(loginV);
            } else {
                showM(LanguageManager.get("duplicate.error"), LanguageManager.get("exist.invite.code"));
            }
        });
        createV.getChildren().addAll(nN, nC, doC);

        joinV = vBox(LanguageManager.get("join"));
        TextField jInp = inp(LanguageManager.get("enter.invite.code"));
        Button doJ = actionBtn(LanguageManager.get("join"), "btn-submit");
        doJ.setOnAction(e -> {
            String code = jInp.getText().trim().toUpperCase();
            if(houseService.joinHouse(code, tempU)) {
                showM(LanguageManager.get("success"), LanguageManager.get("home.joined"));
                switchV(loginV);
            } else {
                showM(LanguageManager.get("invalid.invite.code"), LanguageManager.get("nohome.invite.code"));
            }
        });
        joinV.getChildren().addAll(jInp, doJ);

        loginV.setVisible(true); currentV = loginV;
        for(VBox v : new VBox[]{step1V, step2V, createV, joinV}) {
            v.setVisible(false);
            v.setOpacity(0);
        }
    }

    private void switchV(VBox next) {
        if (currentV == next) return;
        FadeTransition out = new FadeTransition(Duration.millis(200), currentV);
        out.setToValue(0);
        out.setOnFinished(e -> {
            currentV.setVisible(false);
            next.setVisible(true);
            FadeTransition in = new FadeTransition(Duration.millis(250), next);
            in.setFromValue(0); in.setToValue(1); in.play();
            currentV = next;
        });
        out.play();
    }

    private void createModal() {
        modalOverlay = new StackPane();
        modalOverlay.setStyle("-fx-background-color: rgba(15, 23, 42, 0.7);");
        modalOverlay.setVisible(false);
        VBox b = new VBox(20); b.setAlignment(Pos.CENTER); b.setMaxSize(340, 240);
        b.getStyleClass().add("custom-modal");
        mTitle = new Label(); mTitle.getStyleClass().add("modal-title");
        mTitle.setWrapText(true);
        mMsg = new Label(); mMsg.getStyleClass().add("modal-msg");
        mMsg.setWrapText(true);
        Button c = actionBtn(LanguageManager.get("close"), "btn-submit"); c.setOnAction(e -> modalOverlay.setVisible(false));
        b.getChildren().addAll(mTitle, mMsg, c);
        modalOverlay.getChildren().add(b);
    }

    private void showM(String t, String msg) { mTitle.setText(t); mMsg.setText(msg); modalOverlay.setVisible(true); }

    private VBox vBox(String h) {
        VBox v = new VBox(25); v.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(h); l.getStyleClass().add("form-head");
        l.setWrapText(true);
        v.getChildren().add(l); return v;
    }
    private TextField inp(String p) {
        TextField t = new TextField(); t.setPromptText(p);
        t.getStyleClass().add("input-field"); return t;
    }
    private PasswordField pass(String p) {
        PasswordField t = new PasswordField(); t.setPromptText(p);
        t.getStyleClass().add("input-field"); return t;
    }
    private Button actionBtn(String t, String cls) {
        Button b = new Button(t); b.setMaxWidth(Double.MAX_VALUE);
        b.getStyleClass().add(cls);
        b.setWrapText(true);
        return b;
    }
    private Button btnStyle(String t, String cls) {
        Button b = new Button(t); b.getStyleClass().add(cls);
        b.setWrapText(true);
        return b;
    }
    private Button choice(String t) {
        Button b = new Button(t); b.setMaxWidth(Double.MAX_VALUE);
        b.getStyleClass().add("btn-choice");
        b.setWrapText(true);
        return b;
    }

    public static void main(String[] args) { launch(args); }
}