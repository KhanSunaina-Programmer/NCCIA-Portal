package pk.gov.nccia.nccianew;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Random;
import java.util.ArrayList;
import java.util.UUID;
import java.security.MessageDigest;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;

public class NcciaPortalApp extends Application {

    private static final String APP_NAME = "CyberShield PK";
    private static final String APP_SUBTITLE = "Desktop App (Student Project)";
    private static final String SPLASH_DISCLAIMER =
            "STUDENT PROJECT NOTICE: This desktop software is an academic student project built for "
          + "demonstration purposes. It is NOT affiliated with or an official application of NCCIA or any government body.";
    private static final String HUB_DISCLAIMER =
            "DEMO DISCLAIMER: Simulated data and workflows only — do not submit sensitive personal or real financial records.";

    private Stage primaryStage;
    private CitizenUser currentCitizen;
    private AdminOfficer currentAdmin;
    private boolean splashShown = false;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle(APP_NAME + " — " + APP_SUBTITLE);
        if (!splashShown) {
            showSplashScreen();
        } else {
            showLandingPage();
        }
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    private void setStageScene(Node rootNode, double width, double height) {
        ScrollPane outerScroll = wrapInScrollPane(rootNode, false);
        primaryStage.setScene(new Scene(outerScroll, width, height));
        UiStyleHelper.playFadeIn(rootNode);
    }

    private ScrollPane wrapInScrollPane(Node content, boolean transparentBg) {
        if (content instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setFitToHeight(false);
        sp.setPannable(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setPrefViewportWidth(920);
        sp.setPrefViewportHeight(680);
        if (transparentBg) {
            sp.setStyle("-fx-background: " + UiStyleHelper.BG_LIGHT + "; -fx-background-color: " + UiStyleHelper.BG_LIGHT + ";");
        }
        return sp;
    }

    // =========================================================================
    // 0. BIG LOGO + STUDENT PROJECT DISCLAIMER SPLASH WINDOW ON LAUNCH
    // =========================================================================
    private void showSplashScreen() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #050D1A, #0A192F 60%, #0D2B22);");

        VBox centerBox = new VBox(18);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(40));
        centerBox.setMaxWidth(700);

        Canvas logoCanvas = new Canvas(164, 164);
        drawBigAppLogo(logoCanvas.getGraphicsContext2D(), 164);
        logoCanvas.setEffect(new DropShadow(28, Color.web("#10B981", 0.45)));

        Label titleLbl = new Label(APP_NAME.toUpperCase());
        titleLbl.setStyle("-fx-text-fill: white; -fx-font-size: 36px; -fx-font-weight: bold;");

        Label subLbl = new Label(APP_SUBTITLE);
        subLbl.setStyle("-fx-text-fill: " + UiStyleHelper.GOLD_ACCENT + "; -fx-font-size: 14px; -fx-font-weight: bold;");

        VBox disclaimerBox = new VBox(8);
        disclaimerBox.setPadding(new Insets(16, 22, 16, 22));
        disclaimerBox.setStyle("-fx-background-color: rgba(16, 36, 61, 0.92); -fx-background-radius: 12; "
                + "-fx-border-color: " + UiStyleHelper.GOLD_ACCENT + "; -fx-border-radius: 12; -fx-border-width: 1;");
        Label discTitle = new Label("STUDENT PROJECT DISCLAIMER");
        discTitle.setStyle("-fx-text-fill: #FDE047; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label discBody = new Label(SPLASH_DISCLAIMER);
        discBody.setWrapText(true);
        discBody.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 13px; -fx-line-spacing: 3;");
        disclaimerBox.getChildren().addAll(discTitle, discBody);

        Label readyHint = new Label("Review the notice above and select Continue to App to enter the workspace.");
        readyHint.setWrapText(true);
        readyHint.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");

        Button continueNowBtn = UiStyleHelper.primaryButton("Continue to App ->", UiStyleHelper.GOV_GREEN);
        continueNowBtn.setOnAction(e -> {
            splashShown = true;
            showLandingPage();
        });

        centerBox.getChildren().addAll(logoCanvas, titleLbl, subLbl, disclaimerBox, readyHint, continueNowBtn);
        root.setCenter(centerBox);

        setStageScene(root, 1280, 800);
    }

    private void drawBigAppLogo(GraphicsContext gc, double size) {
        gc.clearRect(0, 0, size, size);
        double cx = size / 2.0;
        double cy = size / 2.0;
        double w = size * 0.72;
        double h = size * 0.82;
        double left = cx - w / 2.0;
        double right = cx + w / 2.0;
        double top = cy - h / 2.0;
        double shoulderY = top + h * 0.22;
        double midY = cy + h * 0.06;
        double tipY = top + h;

        double[] xs = {cx, right, right - w * 0.05, cx, left + w * 0.05, left};
        double[] ys = {top, shoulderY, midY, tipY, midY, shoulderY};

        LinearGradient shieldFill = new LinearGradient(
                0, top, 0, tipY, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#14854E")),
                new Stop(1, Color.web("#073B24"))
        );

        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setFill(shieldFill);
        gc.fillPolygon(xs, ys, 6);

        gc.setStroke(Color.web("#EAB308"));
        gc.setLineWidth(Math.max(2.5, size * 0.022));
        gc.strokePolygon(xs, ys, 6);

        double ringR = w * 0.28;
        gc.setFill(Color.web("#0A192F", 0.92));
        gc.fillOval(cx - ringR, cy - ringR - size * 0.02, ringR * 2, ringR * 2);

        gc.setStroke(Color.web("#34D399", 0.55));
        gc.setLineWidth(1.2);
        gc.strokeOval(cx - ringR, cy - ringR - size * 0.02, ringR * 2, ringR * 2);

        double markR = ringR * 1.24;
        gc.setStroke(Color.web("#FDE047", 0.45));
        gc.setLineWidth(1.2);
        gc.strokeLine(cx, cy - markR - size * 0.02, cx, cy + markR - size * 0.02);
        gc.strokeLine(cx - markR, cy - size * 0.02, cx + markR, cy - size * 0.02);

        Font font = Font.font("System", FontWeight.BOLD, Math.max(12, size * 0.175));
        gc.setFont(font);
        gc.setFill(Color.WHITE);

        Text helper = new Text("CS");
        helper.setFont(font);
        double textW = helper.getLayoutBounds().getWidth();
        double textH = helper.getLayoutBounds().getHeight();
        gc.fillText("CS", cx - textW / 2.0, (cy - size * 0.02) + textH * 0.28);
    }

    // =========================================================================
    // 1. ATTRACTIVE DESKTOP HUB (LOGO + 4 CORE OPTIONS + DISTINCT DISCLAIMER BAR)
    // =========================================================================
    private void showLandingPage() {
        currentCitizen = null;
        currentAdmin = null;
        splashShown = true;

        BorderPane appShell = new BorderPane();
        appShell.setStyle("-fx-background-color: linear-gradient(to bottom, #E8EEF5, #F8FAFC 45%, #EEF2F6);");

        HBox topBar = new HBox(12);
        topBar.setPadding(new Insets(12, 24, 12, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: " + UiStyleHelper.NAVY_DARK + "; "
                + "-fx-border-color: #1E293B; -fx-border-width: 0 0 1 0;");

        Canvas miniLogo = new Canvas(36, 36);
        drawBigAppLogo(miniLogo.getGraphicsContext2D(), 36);

        Label appTitle = new Label(APP_NAME.toUpperCase());
        appTitle.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold;");

        Label pillTag = new Label("DESKTOP SUITE");
        pillTag.setStyle("-fx-background-color: rgba(212, 175, 55, 0.18); -fx-text-fill: #FDE047; "
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 999;");

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Label refLbl = new Label("Demo Ref: 1799  |  Police: 15");
        refLbl.setStyle("-fx-text-fill: " + UiStyleHelper.GOLD_ACCENT + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        topBar.getChildren().addAll(miniLogo, appTitle, pillTag, topSpacer, refLbl);
        appShell.setTop(topBar);

        VBox centerHub = new VBox(18);
        centerHub.setAlignment(Pos.CENTER);
        centerHub.setPadding(new Insets(28, 36, 26, 36));

        VBox heroBanner = new VBox(10);
        heroBanner.setAlignment(Pos.CENTER);
        heroBanner.setPadding(new Insets(24, 32, 22, 32));
        heroBanner.setMaxWidth(820);
        heroBanner.setStyle("-fx-background-color: linear-gradient(to right, #0A192F, #0F3D2E); "
                + "-fx-background-radius: 16; -fx-border-color: rgba(212, 175, 55, 0.45); "
                + "-fx-border-radius: 16; -fx-border-width: 1; "
                + "-fx-effect: dropshadow(gaussian, rgba(10, 25, 47, 0.18), 18, 0, 0, 6);");

        Canvas hubLogo = new Canvas(118, 118);
        drawBigAppLogo(hubLogo.getGraphicsContext2D(), 118);
        hubLogo.setEffect(new DropShadow(16, Color.web("#10B981", 0.35)));

        Label hubTitle = new Label(APP_NAME);
        hubTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label hubSub = new Label("Cybercrime Reporting, Case Tracking & PECA Reference Workspace");
        hubSub.setWrapText(true);
        hubSub.setStyle("-fx-font-size: 13px; -fx-text-fill: #CBD5E1;");

        heroBanner.getChildren().addAll(hubLogo, hubTitle, hubSub);

        GridPane optionsGrid = new GridPane();
        optionsGrid.setHgap(18);
        optionsGrid.setVgap(18);
        optionsGrid.setAlignment(Pos.CENTER);
        optionsGrid.setMaxWidth(820);

        Button optComplaint = createAppOptionTile(
                "CITIZEN",
                "Complaint / Login",
                "Citizen sign-in, 4-digit OTP registration & 3-step complaint filing",
                UiStyleHelper.GOV_GREEN
        );
        optComplaint.setOnAction(e -> showCitizenLoginScreen());

        Button optAdmin = createAppOptionTile(
                "COMMAND",
                "Admin",
                "Officer login, inquiry stages, analytics charts & desktop notices",
                UiStyleHelper.NAVY_DARK
        );
        optAdmin.setOnAction(e -> showAdminLoginScreen());

        Button optBooklet = createAppOptionTile(
                "REFERENCE",
                "PECA Booklet",
                "Cybercrime offense categories, investigation stages & punishment guide",
                "#2563EB"
        );
        optBooklet.setOnAction(e -> showPecaBookletWindow());

        Button optAssistance = createAppOptionTile(
                "RESPONSE",
                "Assistance",
                "Immediate safety checklist, helpline numbers & demo threat lookup",
                "#D97706"
        );
        optAssistance.setOnAction(e -> showAssistanceWindow());

        optionsGrid.add(optComplaint, 0, 0);
        optionsGrid.add(optAdmin, 1, 0);
        optionsGrid.add(optBooklet, 0, 1);
        optionsGrid.add(optAssistance, 1, 1);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        optionsGrid.getColumnConstraints().addAll(col1, col2);

        centerHub.getChildren().addAll(heroBanner, optionsGrid);
        appShell.setCenter(wrapInScrollPane(centerHub, false));

        HBox statusBar = new HBox(16);
        statusBar.setPadding(new Insets(10, 24, 10, 24));
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setStyle("-fx-background-color: #FEF3C7; -fx-border-color: #F59E0B; -fx-border-width: 1 0 0 0;");
        Label discText = new Label(HUB_DISCLAIMER);
        discText.setWrapText(true);
        discText.setStyle("-fx-text-fill: #78350F; -fx-font-size: 12px; -fx-font-weight: bold;");
        statusBar.getChildren().add(discText);
        appShell.setBottom(statusBar);

        setStageScene(appShell, 1280, 800);
    }

    private Button createAppOptionTile(String badgeText, String title, String subtitle, String accentColor) {
        VBox tileContent = new VBox(7);
        tileContent.setAlignment(Pos.CENTER_LEFT);
        tileContent.setPadding(new Insets(20));

        Label badge = new Label(badgeText);
        badge.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: " + accentColor + "; "
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 8; -fx-background-radius: 999;");

        Label t = new Label(title);
        t.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");

        Label s = new Label(subtitle);
        s.setWrapText(true);
        s.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

        tileContent.getChildren().addAll(badge, t, s);

        Button btn = new Button();
        btn.setGraphic(tileContent);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(130);
        String baseStyle = "-fx-background-color: white; -fx-background-radius: 14; "
                + "-fx-border-color: " + accentColor + "; -fx-border-width: 0 0 0 6; -fx-border-radius: 14; "
                + "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.09), 12, 0, 0, 3); -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: #F8FAFC; -fx-background-radius: 14; "
                + "-fx-border-color: " + accentColor + "; -fx-border-width: 0 0 0 8; -fx-border-radius: 14; "
                + "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.16), 16, 0, 0, 5); -fx-cursor: hand;";
        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
        return btn;
    }

    private void showPecaBookletWindow() {
        BorderPane pane = createSubModuleShell("PECA Booklet — Cybercrime Categories & Reference");
        VBox box = new VBox(16);
        box.setPadding(new Insets(24));

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        grid.add(createBookletCard(
                "1. Online Harassment & Blackmail (PECA Sec. 21 & 24)",
                "• Scope: Cyberstalking, threats or sharing private media, extortion.\n"
              + "• Demo Triage: Automatic Urgent Inquiry (24-Hour Priority Target).\n"
              + "• Reference Punishment: Up to 3–5 years imprisonment and/or fine up to PKR 5 Million.",
                "#DC2626"
        ), 0, 0);

        grid.add(createBookletCard(
                "2. Financial Fraud & Phishing (PECA Sec. 13 & 14)",
                "• Scope: Fake calls, OTP theft, unauthorized transfers, scam listings.\n"
              + "• Demo Triage: Standard 48-Hour Triage + Draft Bank Freeze Letter.\n"
              + "• Reference Punishment: Up to 3 years imprisonment and/or fine up to PKR 1 Million.",
                "#D97706"
        ), 1, 0);

        grid.add(createBookletCard(
                "3. Hacking & Identity Theft (PECA Sec. 3, 4 & 16)",
                "• Scope: Unauthorized account access or fake impersonation profiles.\n"
              + "• Demo Wing: Digital Forensics & Account Recovery Cell.\n"
              + "• Reference Punishment: Up to 3 years imprisonment and/or fine up to PKR 1 Million.",
                "#2563EB"
        ), 0, 1);

        grid.add(createBookletCard(
                "4. Defamation, Spoofing & Other Offenses (PECA Sec. 20 & 26)",
                "• Scope: Online defamation, spoofing, malicious code, or other digital offenses.\n"
              + "• Demo Stages: Triage -> ~15d Verification -> ~45d Inquiry -> 90+d FIR.\n"
              + "• Reference Punishment: Up to 3 years imprisonment and/or statutory fines.",
                "#0F5132"
        ), 1, 1);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        box.getChildren().add(grid);
        pane.setCenter(wrapInScrollPane(box, true));
        setStageScene(pane, 1280, 800);
    }

    private void showAssistanceWindow() {
        BorderPane pane = createSubModuleShell("Assistance — Immediate Safety & Response Steps");
        VBox box = new VBox(18);
        box.setPadding(new Insets(24));

        HBox stepsRow = new HBox(16);
        stepsRow.getChildren().addAll(
                createStepCard("1. Preserve Records", "Do not pay demands or delete chats, URLs, or SMS alerts; keep original unedited screenshots."),
                createStepCard("2. Contact Bank & 1799", "For payment fraud, contact your bank immediately to block the channel, then call reference helpline 1799."),
                createStepCard("3. Seal Evidence", "Log in under Complaint / Login, attach your screenshot for SHA-256 hashing, and generate a draft freeze letter."),
                createStepCard("4. Physical Danger", "If someone faces immediate physical threat, contact Police Emergency 15 or Rescue 1122.")
        );

        VBox lookupCard = UiStyleHelper.createCard();
        Label lookupTitle = new Label("Demo Threat Check (Phone / Account / Link)");
        lookupTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        HBox row = new HBox(10);
        TextField field = new TextField();
        field.setPromptText("Enter a number, account, or URL to check demo status...");
        HBox.setHgrow(field, Priority.ALWAYS);
        Button checkBtn = UiStyleHelper.primaryButton("Check Status", UiStyleHelper.NAVY_DARK);
        Label resLbl = new Label("Enter a value above to run a demo check.");
        resLbl.setWrapText(true);
        checkBtn.setOnAction(e -> {
            resLbl.setText(NcciaDatabase.checkThreatDatabase(field.getText()));
            resLbl.setStyle("-fx-text-fill: #92400E; -fx-font-weight: bold; -fx-font-size: 12px;");
        });
        row.getChildren().addAll(field, checkBtn);
        lookupCard.getChildren().addAll(lookupTitle, row, resLbl);

        box.getChildren().addAll(stepsRow, lookupCard);
        pane.setCenter(wrapInScrollPane(box, true));
        setStageScene(pane, 1280, 800);
    }

    private BorderPane createSubModuleShell(String moduleTitle) {
        BorderPane pane = new BorderPane();
        pane.setStyle("-fx-background-color: " + UiStyleHelper.BG_LIGHT + ";");

        HBox bar = new HBox(14);
        bar.setPadding(new Insets(12, 24, 12, 24));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: " + UiStyleHelper.NAVY_DARK + ";");

        Button backBtn = UiStyleHelper.outlineButton("<- Back to App Hub", UiStyleHelper.GOLD_ACCENT);
        backBtn.setOnAction(e -> showLandingPage());

        Label lbl = new Label(moduleTitle);
        lbl.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold;");

        bar.getChildren().addAll(backBtn, lbl);
        pane.setTop(bar);
        return pane;
    }

    private VBox createBookletCard(String title, String body, String accentColor) {
        VBox card = UiStyleHelper.createCard();
        card.setStyle(card.getStyle() + "-fx-border-color: " + accentColor + "; -fx-border-width: 0 0 0 5;");
        Label t = new Label(title);
        t.setWrapText(true);
        t.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        Label b = new Label(body);
        b.setWrapText(true);
        b.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155; -fx-line-spacing: 3;");
        card.getChildren().addAll(t, b);
        return card;
    }

    private VBox createStepCard(String stepTitle, String desc) {
        VBox card = UiStyleHelper.createCard();
        card.setPrefWidth(260);
        Label t = new Label(stepTitle);
        t.setWrapText(true);
        t.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + UiStyleHelper.GOV_GREEN + ";");
        Label d = new Label(desc);
        d.setWrapText(true);
        d.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");
        card.getChildren().addAll(t, d);
        return card;
    }

    // =========================================================================
    // 2. CITIZEN LOGIN & SIGN UP (WITH HIDE/SHOW PASSWORD, VALIDATION & 4-DIGIT OTP)
    // =========================================================================
    private void showCitizenLoginScreen() {
        VBox container = new VBox(18);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(40));
        container.setStyle("-fx-background-color: linear-gradient(to bottom right, #0A192F, #0F5132);");

        VBox card = UiStyleHelper.createCard();
        card.setMaxWidth(440);
        card.setPadding(new Insets(30));

        Label title = new Label(APP_NAME + " Citizen App Login (Demo)");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        Label sub = new Label(HUB_DISCLAIMER);
        sub.setWrapText(true);
        sub.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        TextField emailField = new TextField();
        emailField.setPromptText("Enter your registered Email");

        PasswordField passHidden = new PasswordField();
        passHidden.setPromptText("Enter Password");
        TextField passVisible = new TextField();
        passVisible.setManaged(false);
        passVisible.setVisible(false);
        passHidden.textProperty().bindBidirectional(passVisible.textProperty());

        CheckBox showPassCheck = new CheckBox("Show Password");
        showPassCheck.setOnAction(e -> {
            boolean show = showPassCheck.isSelected();
            passVisible.setVisible(show);
            passVisible.setManaged(show);
            passHidden.setVisible(!show);
            passHidden.setManaged(!show);
        });

        Label statusLbl = new Label();
        statusLbl.setWrapText(true);
        statusLbl.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px; -fx-font-weight: bold;");

        Button loginBtn = UiStyleHelper.primaryButton("Login to Citizen App", UiStyleHelper.GOV_GREEN);
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setOnAction(e -> {
            CitizenUser user = NcciaDatabase.authenticateCitizen(emailField.getText(), passHidden.getText());
            if (user != null) {
                currentCitizen = user;
                showCitizenDashboard();
            } else {
                statusLbl.setText("Invalid email or password. Sign up or check your credentials.");
            }
        });

        Button signUpLink = new Button("Don't have an account? Sign Up & Verify OTP");
        signUpLink.setStyle("-fx-background-color: transparent; -fx-text-fill: #0F5132; -fx-font-weight: bold; -fx-cursor: hand;");
        signUpLink.setOnAction(e -> showCitizenSignUpScreen());

        Button backHomeBtn = new Button("<- Back to App Hub");
        backHomeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748B; -fx-cursor: hand;");
        backHomeBtn.setOnAction(e -> showLandingPage());

        card.getChildren().addAll(
                title, sub,
                new Label("Email Address:"), emailField,
                new Label("Password:"), passHidden, passVisible, showPassCheck,
                statusLbl, loginBtn, signUpLink, backHomeBtn
        );

        container.getChildren().add(card);
        setStageScene(container, 1280, 800);
    }

    private void showCitizenSignUpScreen() {
        VBox container = new VBox(15);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(30));
        container.setStyle("-fx-background-color: linear-gradient(to bottom right, #0A192F, #0F5132);");

        VBox card = UiStyleHelper.createCard();
        card.setMaxWidth(520);
        card.setPadding(new Insets(28));

        Label title = new Label("Create " + APP_NAME + " Citizen Account (Demo)");
        title.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name (as per CNIC)");

        TextField emailField = new TextField();
        emailField.setPromptText("Email Address (e.g. ali@gmail.com)");

        TextField phoneField = new TextField();
        phoneField.setPromptText("+923001234567 (Country code + digits only)");
        Label phoneHint = new Label("Format: +92 followed by 10 digits");
        phoneHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        phoneField.textProperty().addListener((obs, oldV, newV) -> {
            if (newV.matches("\\+\\d{11,13}")) {
                phoneField.setStyle("-fx-border-color: #16A34A; -fx-border-width: 1.5;");
                phoneHint.setText("Valid phone number format");
                phoneHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #16A34A;");
            } else {
                phoneField.setStyle("-fx-border-color: #DC2626; -fx-border-width: 1.5;");
                phoneHint.setText("Red Alert: Enter country code + digits only (e.g. +923001234567)");
                phoneHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #DC2626;");
            }
        });

        TextField cnicField = new TextField();
        cnicField.setPromptText("13-digit CNIC without dashes (e.g. 3740512345678)");
        Label cnicHint = new Label("Must be strictly 13 digits");
        cnicHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        cnicField.textProperty().addListener((obs, oldV, newV) -> {
            if (newV.matches("\\d{13}")) {
                cnicField.setStyle("-fx-border-color: #16A34A; -fx-border-width: 1.5;");
                cnicHint.setText("Valid 13-digit CNIC");
                cnicHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #16A34A;");
            } else {
                cnicField.setStyle("-fx-border-color: #DC2626; -fx-border-width: 1.5;");
                cnicHint.setText("Red Alert: CNIC must contain ONLY 13 numeric digits (" + newV.length() + "/13)");
                cnicHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #DC2626;");
            }
        });

        DatePicker dobPicker = new DatePicker(LocalDate.of(2000, 1, 1));
        dobPicker.setMaxWidth(Double.MAX_VALUE);

        TextField addressField = new TextField();
        addressField.setPromptText("Complete Residential Address & City");

        PasswordField passHidden = new PasswordField();
        passHidden.setPromptText("Create Password (min 6 characters)");
        TextField passVisible = new TextField();
        passVisible.setManaged(false);
        passVisible.setVisible(false);
        passHidden.textProperty().bindBidirectional(passVisible.textProperty());
        CheckBox showPass = new CheckBox("Show Password");
        showPass.setOnAction(e -> {
            boolean s = showPass.isSelected();
            passVisible.setVisible(s);
            passVisible.setManaged(s);
            passHidden.setVisible(!s);
            passHidden.setManaged(!s);
        });

        Label errLbl = new Label();
        errLbl.setWrapText(true);
        errLbl.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold; -fx-font-size: 12px;");

        Button registerBtn = UiStyleHelper.primaryButton("Send 4-Digit OTP & Verify Account", UiStyleHelper.GOV_GREEN);
        registerBtn.setMaxWidth(Double.MAX_VALUE);

        registerBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String cnic = cnicField.getText().trim();
            String addr = addressField.getText().trim();
            String pass = passHidden.getText();
            LocalDate dob = dobPicker.getValue();

            if (name.isEmpty() || !email.contains("@") || addr.isEmpty() || pass.length() < 6 || dob == null) {
                errLbl.setText("Please fill all fields properly (valid email, address, DOB, and 6+ char password).");
                return;
            }
            if (!phone.matches("\\+\\d{11,13}")) {
                errLbl.setText("Invalid Phone: Must start with country code + followed by digits only.");
                return;
            }
            if (!cnic.matches("\\d{13}")) {
                errLbl.setText("Invalid CNIC: Must be strictly 13 numeric digits.");
                return;
            }
            if (NcciaDatabase.emailExists(email)) {
                errLbl.setText("An account with this email already exists.");
                return;
            }

            int otpCode = 1000 + new Random().nextInt(9000);
            TextInputDialog otpDialog = new TextInputDialog();
            otpDialog.setTitle(APP_NAME + " Demo OTP Verification");
            otpDialog.setHeaderText("Your 4-Digit Verification OTP is: " + otpCode);
            otpDialog.setContentText("Enter the 4-digit OTP to complete registration:");

            otpDialog.showAndWait().ifPresent(entered -> {
                if (entered.trim().equals(String.valueOf(otpCode))) {
                    CitizenUser newUser = new CitizenUser(name, email, pass, phone, cnic, addr, dob);
                    NcciaDatabase.addCitizen(newUser);
                    Alert ok = new Alert(Alert.AlertType.INFORMATION,
                            "Account verified and saved in demo memory! Please log in now.");
                    ok.showAndWait();
                    showCitizenLoginScreen();
                } else {
                    errLbl.setText("Incorrect OTP entered! Registration cancelled. Try again.");
                }
            });
        });

        Button backBtn = new Button("<- Already have an account? Back to Login");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #0F5132; -fx-font-weight: bold;");
        backBtn.setOnAction(e -> showCitizenLoginScreen());

        card.getChildren().addAll(
                title,
                new Label("Full Name:"), nameField,
                new Label("Email Address:"), emailField,
                new Label("Phone Number (with Country Code):"), phoneField, phoneHint,
                new Label("CNIC (13 Digits Only):"), cnicField, cnicHint,
                new Label("Date of Birth:"), dobPicker,
                new Label("Postal Address:"), addressField,
                new Label("Password:"), passHidden, passVisible, showPass,
                errLbl, registerBtn, backBtn
        );

        container.getChildren().add(card);
        setStageScene(container, 1280, 800);
    }

    // =========================================================================
    // 3. ADMIN LOGIN (NO DEFAULT CREDENTIALS SHOWN; ONLY EXISTING ADMINS ADD ADMINS)
    // =========================================================================
    private void showAdminLoginScreen() {
        VBox container = new VBox(18);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(40));
        container.setStyle("-fx-background-color: #06101F;");

        VBox card = UiStyleHelper.createCard();
        card.setMaxWidth(450);
        card.setPadding(new Insets(30));

        Label badge = new Label("STUDENT DEMO ADMIN PORTAL");
        badge.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #92400E; -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 12;");

        Label title = new Label(APP_NAME + " Command & Admin Login (Demo)");
        title.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");

        Label note = new Label("Note: Public admin registration is disabled. New demo admins can only be provisioned by an active Admin inside the Command Portal.");
        note.setWrapText(true);
        note.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");

        TextField emailField = new TextField();
        emailField.setPromptText("Enter official / demo officer email");

        TextField staffCodeField = new TextField();
        staffCodeField.setPromptText("Enter unique staff code");

        PasswordField passHidden = new PasswordField();
        passHidden.setPromptText("Enter officer password");

        TextField passVisible = new TextField();
        passVisible.setPromptText("Enter officer password");
        passVisible.setManaged(false);
        passVisible.setVisible(false);
        passHidden.textProperty().bindBidirectional(passVisible.textProperty());

        CheckBox showPass = new CheckBox("Show Password");
        showPass.setOnAction(e -> {
            boolean s = showPass.isSelected();
            passVisible.setVisible(s);
            passVisible.setManaged(s);
            passHidden.setVisible(!s);
            passHidden.setManaged(!s);
        });

        Label errLbl = new Label();
        errLbl.setWrapText(true);
        errLbl.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold; -fx-font-size: 12px;");

        Button loginBtn = UiStyleHelper.primaryButton("Authenticate Officer & Enter System", UiStyleHelper.NAVY_DARK);
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setOnAction(e -> {
            AdminOfficer officer = NcciaDatabase.authenticateAdmin(
                    emailField.getText(), passHidden.getText(), staffCodeField.getText());
            if (officer != null) {
                currentAdmin = officer;
                showAdminDashboard();
            } else {
                errLbl.setText("Authentication Failed. Check Email, Password, and Unique Staff Code.");
            }
        });

        Button backBtn = new Button("<- Return to App Hub");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #475569;");
        backBtn.setOnAction(e -> showLandingPage());

        card.getChildren().addAll(
                badge, title, note,
                new Label("Official Email:"), emailField,
                new Label("Unique Staff Code:"), staffCodeField,
                new Label("Password:"), passHidden, passVisible, showPass,
                errLbl, loginBtn, backBtn
        );

        container.getChildren().add(card);
        setStageScene(container, 1280, 800);
    }

    // =========================================================================
    // 4. CITIZEN DASHBOARD (VERTICAL SIDEBAR MENU + ALL USER FEATURES)
    // =========================================================================
    private void showCitizenDashboard() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + UiStyleHelper.BG_LIGHT + ";");

        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(14, 28, 14, 28));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: " + UiStyleHelper.NAVY_DARK + ";");
        Label title = new Label(APP_NAME.toUpperCase() + " CITIZEN APP (DEMO)  |  Welcome, " + currentCitizen.getFullName());
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label cnicTag = new Label("CNIC: " + currentCitizen.getCnic());
        cnicTag.setStyle("-fx-text-fill: " + UiStyleHelper.GOLD_ACCENT + "; -fx-font-weight: bold;");
        topBar.getChildren().addAll(title, sp, cnicTag);
        root.setTop(topBar);

        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(245);
        sidebar.setPadding(new Insets(22, 14, 22, 14));
        sidebar.setStyle("-fx-background-color: " + UiStyleHelper.NAVY_MID + ";");

        Button btnDash = sidebarButton("Dashboard & Threat Check");
        Button btnFile = sidebarButton("+ File New Complaint");
        Button btnApps = sidebarButton("My Applications & Copies");
        Button btnTrack = sidebarButton("Live Stage & Timeline");
        Button btnNotif = sidebarButton("System Notifications");
        Button btnProfile = sidebarButton("My Profile");
        Button btnSettings = sidebarButton("Account Settings");
        Region sideSpacer = new Region();
        VBox.setVgrow(sideSpacer, Priority.ALWAYS);
        Button btnLogout = UiStyleHelper.primaryButton("Logout to App Hub", UiStyleHelper.URGENT_RED);
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setOnAction(e -> showLandingPage());

        sidebar.getChildren().addAll(btnDash, btnFile, btnApps, btnTrack, btnNotif, btnProfile, btnSettings, sideSpacer, btnLogout);
        root.setLeft(wrapInScrollPane(sidebar, false));

        StackPane contentPane = new StackPane();
        contentPane.setPadding(new Insets(22));
        root.setCenter(contentPane);

        btnDash.setOnAction(e -> setCenterWithFade(contentPane, buildCitizenHomeView(contentPane)));
        btnFile.setOnAction(e -> setCenterWithFade(contentPane, buildFileComplaintWizard(contentPane)));
        btnApps.setOnAction(e -> setCenterWithFade(contentPane, buildMyApplicationsView()));
        btnTrack.setOnAction(e -> setCenterWithFade(contentPane, buildLiveTrackingView()));
        btnNotif.setOnAction(e -> setCenterWithFade(contentPane, buildCitizenNotificationsView()));
        btnProfile.setOnAction(e -> setCenterWithFade(contentPane, buildCitizenProfileView()));
        btnSettings.setOnAction(e -> setCenterWithFade(contentPane, buildCitizenSettingsView()));

        setCenterWithFade(contentPane, buildCitizenHomeView(contentPane));

        setStageScene(root, 1280, 800);
    }

    private Button sidebarButton(String text) {
        Button btn = new Button(text);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setMaxWidth(Double.MAX_VALUE);
        String normal = "-fx-background-color: transparent; -fx-text-fill: #E2E8F0; -fx-font-size: 13px; "
                + "-fx-font-weight: bold; -fx-padding: 11 14; -fx-background-radius: 8; -fx-cursor: hand;";
        String hover = "-fx-background-color: #1E3A5F; -fx-text-fill: white; -fx-font-size: 13px; "
                + "-fx-font-weight: bold; -fx-padding: 11 14; -fx-background-radius: 8; -fx-cursor: hand;";
        btn.setStyle(normal);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(normal));
        return btn;
    }

    private void setCenterWithFade(StackPane pane, Node view) {
        pane.getChildren().setAll(wrapInScrollPane(view, true));
        UiStyleHelper.playFadeIn(view);
    }

    private VBox buildCitizenHomeView(StackPane contentPane) {
        VBox box = new VBox(18);
        long myCount = NcciaDatabase.getComplaints().stream()
                .filter(c -> c.getCitizenEmail().equalsIgnoreCase(currentCitizen.getEmail())).count();

        Label heading = new Label("Citizen Overview & Quick Actions (" + HUB_DISCLAIMER + ")");
        heading.setWrapText(true);
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                createMetricCard("My Submitted Complaints", String.valueOf(myCount), UiStyleHelper.GOV_GREEN),
                createMetricCard("Initial Triage SLA", "24h Urgent / 48h Standard", UiStyleHelper.NAVY_DARK),
                createMetricCard("PECA Verification Window", "~15 Days", "#D97706"),
                createMetricCard("Formal Inquiry Window", "~45 Days (90+ FIR)", "#2563EB")
        );

        VBox actionCard = UiStyleHelper.createCard();
        Label actTitle = new Label("Need to Report a Cybercrime? (Student Demo)");
        actTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Label actDesc = new Label("Use our 3-step guided complaint wizard. Harassment/Blackmail cases are automatically escalated to Urgent Inquiry (24-Hour Priority).");
        actDesc.setWrapText(true);
        Button startWizardBtn = UiStyleHelper.primaryButton("Lodge New Cybercrime Complaint ->", UiStyleHelper.GOV_GREEN);
        startWizardBtn.setOnAction(e -> setCenterWithFade(contentPane, buildFileComplaintWizard(contentPane)));
        actionCard.getChildren().addAll(actTitle, actDesc, startWizardBtn);

        VBox verifyCard = UiStyleHelper.createCard();
        Label vTitle = new Label("Instant 'Verify Before You Pay' Threat Lookup (Demo)");
        vTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        HBox row = new HBox(10);
        TextField queryField = new TextField();
        queryField.setPromptText("Enter suspect phone number, bank account, or URL...");
        HBox.setHgrow(queryField, Priority.ALWAYS);
        Button scanBtn = UiStyleHelper.primaryButton("Verify Now", UiStyleHelper.NAVY_DARK);
        row.getChildren().addAll(queryField, scanBtn);
        Label resLbl = new Label("Check any seller or caller against demo records.");
        resLbl.setWrapText(true);
        scanBtn.setOnAction(e -> resLbl.setText(NcciaDatabase.checkThreatDatabase(queryField.getText())));
        verifyCard.getChildren().addAll(vTitle, row, resLbl);

        box.getChildren().addAll(heading, stats, actionCard, verifyCard);
        return box;
    }

    private VBox buildFileComplaintWizard(StackPane contentPane) {
        VBox wizard = new VBox(18);
        Label title = new Label("Lodge " + APP_NAME + " Cybercrime Complaint (3-Step Demo Wizard)");
        title.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");

        VBox step1Box = UiStyleHelper.createCard();
        VBox step2Box = UiStyleHelper.createCard();
        VBox step3Box = UiStyleHelper.createCard();

        Label s1Lbl = new Label("Step 1 of 3: Incident Classification & Platform");
        s1Lbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.GOV_GREEN + ";");

        ComboBox<String> categoryBox = new ComboBox<>(FXCollections.observableArrayList(
                "Online Harassment / Blackmail",
                "Financial Fraud / E-Commerce Scam",
                "Hacking / Unauthorized Account Access",
                "Identity Theft / Fake Profile",
                "Other"
        ));
        categoryBox.setValue("Online Harassment / Blackmail");
        categoryBox.setMaxWidth(Double.MAX_VALUE);

        TextField otherCategoryField = new TextField();
        otherCategoryField.setPromptText("Specify custom cybercrime category...");
        otherCategoryField.setVisible(false);
        otherCategoryField.setManaged(false);

        Label liveUrgencyPreview = new Label("Auto-Triage Preview: URGENT INQUIRY (24-Hour Priority Response)");
        liveUrgencyPreview.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");

        categoryBox.setOnAction(e -> {
            String sel = categoryBox.getValue();
            boolean isOther = "Other".equals(sel);
            otherCategoryField.setVisible(isOther);
            otherCategoryField.setManaged(isOther);

            if (sel.contains("Harassment")) {
                liveUrgencyPreview.setText("Auto-Triage Preview: URGENT INQUIRY (24-Hour Priority Response)");
                liveUrgencyPreview.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
            } else {
                liveUrgencyPreview.setText("Auto-Triage Preview: STANDARD PECA TIMELINE (48-Hour Initial Triage)");
                liveUrgencyPreview.setStyle("-fx-text-fill: #166534; -fx-font-weight: bold;");
            }
        });

        ComboBox<String> platformBox = new ComboBox<>(FXCollections.observableArrayList(
                "WhatsApp", "Instagram", "Facebook", "Bank App / IBAN", "JazzCash / EasyPaisa", "Website / Phishing Link", "Other"
        ));
        platformBox.setValue("WhatsApp");
        platformBox.setMaxWidth(Double.MAX_VALUE);

        TextField otherPlatformField = new TextField();
        otherPlatformField.setPromptText("Specify custom platform / app name...");
        otherPlatformField.setVisible(false);
        otherPlatformField.setManaged(false);
        platformBox.setOnAction(e -> {
            boolean isOther = "Other".equals(platformBox.getValue());
            otherPlatformField.setVisible(isOther);
            otherPlatformField.setManaged(isOther);
        });

        Button toStep2Btn = UiStyleHelper.primaryButton("Proceed to Step 2 (Incident & Evidence) ->", UiStyleHelper.NAVY_DARK);
        step1Box.getChildren().addAll(
                s1Lbl,
                new Label("Select Cybercrime Category:"), categoryBox, otherCategoryField, liveUrgencyPreview,
                new Label("Select Platform Where Incident Occurred:"), platformBox, otherPlatformField,
                toStep2Btn
        );

        step2Box.setVisible(false);
        step2Box.setManaged(false);
        Label s2Lbl = new Label("Step 2 of 3: Suspect Details & Digital Evidence");
        s2Lbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.GOV_GREEN + ";");

        TextField suspectField = new TextField();
        suspectField.setPromptText("Suspect Phone (+92300...), Bank/Wallet Number, or Profile URL");

        TextField lossField = new TextField("0");
        lossField.setPromptText("Financial Loss in PKR (enter 0 if none)");

        DatePicker incidentDatePicker = new DatePicker(LocalDate.now());
        incidentDatePicker.setMaxWidth(Double.MAX_VALUE);

        TextArea descArea = new TextArea();
        descArea.setPromptText("Describe the incident clearly in chronological order...");
        descArea.setPrefRowCount(4);

        final File[] chosenFile = {null};
        Label fileLbl = new Label("No evidence file selected yet (Screenshots/Images will be displayed in your receipt).");
        Button attachBtn = UiStyleHelper.outlineButton("Attach Evidence File / Screenshot", UiStyleHelper.NAVY_DARK);
        attachBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Select Screenshot or Evidence Document");
            File f = fc.showOpenDialog(primaryStage);
            if (f != null) {
                chosenFile[0] = f;
                fileLbl.setText("Attached: " + f.getName() + " (Ready for SHA-256 Digital Seal)");
                fileLbl.setStyle("-fx-text-fill: #166534; -fx-font-weight: bold;");
            }
        });

        HBox step2Nav = new HBox(12);
        Button backTo1Btn = UiStyleHelper.outlineButton("<- Previous", "#64748B");
        Button toStep3Btn = UiStyleHelper.primaryButton("Proceed to Step 3 (Preview & Submit) ->", UiStyleHelper.NAVY_DARK);
        step2Nav.getChildren().addAll(backTo1Btn, toStep3Btn);

        step2Box.getChildren().addAll(
                s2Lbl,
                new Label("Suspect Number / Account / URL:"), suspectField,
                new Label("Financial Loss (PKR):"), lossField,
                new Label("Date of Incident:"), incidentDatePicker,
                new Label("Detailed Statement:"), descArea,
                attachBtn, fileLbl,
                step2Nav
        );

        step3Box.setVisible(false);
        step3Box.setManaged(false);
        Label s3Lbl = new Label("Step 3 of 3: Preview Your Complaint Copy Before Submission");
        s3Lbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.GOV_GREEN + ";");

        TextArea previewArea = new TextArea();
        previewArea.setEditable(false);
        previewArea.setPrefRowCount(10);
        previewArea.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");

        HBox step3Nav = new HBox(12);
        Button backTo2Btn = UiStyleHelper.outlineButton("<- Previous (Edit Details)", "#64748B");
        Button submitFinalBtn = UiStyleHelper.primaryButton("Submit Demo Complaint", UiStyleHelper.GOV_GREEN);
        step3Nav.getChildren().addAll(backTo2Btn, submitFinalBtn);

        step3Box.getChildren().addAll(s3Lbl, previewArea, step3Nav);

        toStep2Btn.setOnAction(e -> {
            step1Box.setVisible(false); step1Box.setManaged(false);
            step2Box.setVisible(true); step2Box.setManaged(true);
            UiStyleHelper.playFadeIn(step2Box);
        });

        backTo1Btn.setOnAction(e -> {
            step2Box.setVisible(false); step2Box.setManaged(false);
            step1Box.setVisible(true); step1Box.setManaged(true);
            UiStyleHelper.playFadeIn(step1Box);
        });

        toStep3Btn.setOnAction(e -> {
            String finalCat = "Other".equals(categoryBox.getValue())
                    ? "Other: " + otherCategoryField.getText().trim() : categoryBox.getValue();
            String finalPlat = "Other".equals(platformBox.getValue())
                    ? "Other: " + otherPlatformField.getText().trim() : platformBox.getValue();

            previewArea.setText(
                    "=== " + APP_NAME.toUpperCase() + " DEMO COMPLAINT PREVIEW ===\n"
                  + "Complainant Name : " + currentCitizen.getFullName() + "\n"
                  + "Complainant CNIC : " + currentCitizen.getCnic() + "\n"
                  + "Contact Phone    : " + currentCitizen.getPhone() + "\n"
                  + "Crime Category   : " + finalCat + "\n"
                  + "Platform         : " + finalPlat + "\n"
                  + "Suspect Target   : " + suspectField.getText() + "\n"
                  + "Financial Loss   : PKR " + lossField.getText() + "\n"
                  + "Incident Date    : " + incidentDatePicker.getValue() + "\n"
                  + "Attached File    : " + (chosenFile[0] != null ? chosenFile[0].getName() : "None") + "\n"
                  + "----------------------------------------\n"
                  + "Statement:\n" + descArea.getText()
            );
            step2Box.setVisible(false); step2Box.setManaged(false);
            step3Box.setVisible(true); step3Box.setManaged(true);
            UiStyleHelper.playFadeIn(step3Box);
        });

        backTo2Btn.setOnAction(e -> {
            step3Box.setVisible(false); step3Box.setManaged(false);
            step2Box.setVisible(true); step2Box.setManaged(true);
            UiStyleHelper.playFadeIn(step2Box);
        });

        submitFinalBtn.setOnAction(e -> {
            double loss = 0;
            try { loss = Double.parseDouble(lossField.getText().trim()); } catch (Exception ignored) {}

            String finalCat = "Other".equals(categoryBox.getValue())
                    ? "Other: " + otherCategoryField.getText().trim() : categoryBox.getValue();
            String finalPlat = "Other".equals(platformBox.getValue())
                    ? "Other: " + otherPlatformField.getText().trim() : platformBox.getValue();

            EvidenceRecord ev = new EvidenceRecord(chosenFile[0]);
            Complaint comp = new Complaint(
                    currentCitizen.getFullName(), currentCitizen.getEmail(),
                    currentCitizen.getCnic(), currentCitizen.getPhone(),
                    finalCat, finalPlat, suspectField.getText(),
                    loss, String.valueOf(incidentDatePicker.getValue()),
                    descArea.getText(), ev
            );
            NcciaDatabase.addComplaint(comp);

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Complaint Registered (Demo)");
            success.setHeaderText("Submitted! Reference ID: " + comp.getComplaintId());
            success.setContentText("Assigned Wing: " + comp.getAssignedDepartment()
                    + "\nUrgency Status: " + (comp.isUrgent() ? "URGENT (24h Priority)" : "Standard (48h Initial Triage)")
                    + "\nEvidence SHA-256 Seal: " + ev.getSha256Seal());
            success.showAndWait();

            setCenterWithFade(contentPane, buildMyApplicationsView());
        });

        wizard.getChildren().addAll(title, step1Box, step2Box, step3Box);
        return wizard;
    }

    private VBox buildMyApplicationsView() {
        VBox box = new VBox(16);
        Label title = new Label("My Submitted Applications & Digital Receipts (Demo)");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        box.getChildren().add(title);

        for (Complaint c : NcciaDatabase.getComplaints()) {
            if (!c.getCitizenEmail().equalsIgnoreCase(currentCitizen.getEmail())) continue;

            VBox card = UiStyleHelper.createCard();
            HBox topRow = new HBox(12);
            topRow.setAlignment(Pos.CENTER_LEFT);
            Label idLbl = new Label(c.getComplaintId() + " — " + c.getCrimeCategory());
            idLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            topRow.getChildren().addAll(idLbl, sp, UiStyleHelper.createStatusBadge(c.isUrgent()));

            Label meta = new Label(
                    "Platform: " + c.getPlatform() + "  |  Suspect Target: " + c.getSuspectIdentifier()
                  + "  |  Reported Loss: PKR " + String.format("%,.0f", c.getFinancialLossPkr())
                  + "\nAssigned Wing: " + c.getAssignedDepartment()
                  + "\nCurrent Inquiry Stage: " + c.getCurrentStage() + " (" + c.getCurrentStageTimeline() + ")"
                  + "\nTotal Expected Case Resolution Timeline: " + c.getTotalExpectedTimeline()
                  + "\nOfficer Remarks: " + c.getOfficerRemarks()
            );
            meta.setWrapText(true);
            meta.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155; -fx-line-spacing: 3;");

            Label statementLbl = new Label("Submitted Statement Copy: \"" + c.getDescription() + "\"");
            statementLbl.setWrapText(true);
            statementLbl.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 10; -fx-background-radius: 8; -fx-text-fill: #1E293B;");

            HBox evidenceBox = new HBox(15);
            evidenceBox.setAlignment(Pos.CENTER_LEFT);
            evidenceBox.setPadding(new Insets(10));
            evidenceBox.setStyle("-fx-background-color: #EFF6FF; -fx-background-radius: 8;");

            VBox evText = new VBox(4);
            Label evHead = new Label("Attached Evidence: " + c.getEvidence().getFileName());
            evHead.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E40AF;");
            Label evHash = new Label("SHA-256 Tamper Seal: " + c.getEvidence().getSha256Seal() + " | " + c.getEvidence().getCustodyLog());
            evHash.setStyle("-fx-font-size: 11px; -fx-text-fill: #334155;");
            evText.getChildren().addAll(evHead, evHash);
            evidenceBox.getChildren().add(evText);

            if (!c.getEvidence().getFilePath().isEmpty()) {
                try {
                    File imgFile = new File(c.getEvidence().getFilePath());
                    if (imgFile.exists()) {
                        ImageView iv = new ImageView(new Image(imgFile.toURI().toString(), 110, 80, true, true));
                        evidenceBox.getChildren().add(iv);
                    }
                } catch (Exception ignored) {}
            }

            HBox buttons = new HBox(12);
            Button exportReceiptBtn = UiStyleHelper.outlineButton("Download Demo Receipt (.txt)", UiStyleHelper.NAVY_DARK);
            exportReceiptBtn.setOnAction(e -> saveTextToFile(c.getComplaintId() + "_Receipt.txt",
                    APP_NAME.toUpperCase() + " DEMO COMPLAINT COPY\nID: " + c.getComplaintId() + "\nName: " + c.getCitizenName()
                  + "\nCategory: " + c.getCrimeCategory() + "\nStage: " + c.getCurrentStage()
                  + "\nStage Timeline: " + c.getCurrentStageTimeline()
                  + "\nEvidence Seal: " + c.getEvidence().getSha256Seal()
                  + "\nStatement: " + c.getDescription()
                  + "\n" + HUB_DISCLAIMER));

            buttons.getChildren().add(exportReceiptBtn);

            if (c.getFinancialLossPkr() > 0 || c.getCrimeCategory().toLowerCase().contains("financial")) {
                Button freezeBtn = UiStyleHelper.primaryButton("Generate Draft Bank Freeze Letter", "#D97706");
                freezeBtn.setOnAction(e -> {
                    Alert letterDialog = new Alert(Alert.AlertType.INFORMATION);
                    letterDialog.setTitle("Draft Bank Freeze Request Letter");
                    letterDialog.setHeaderText("Student Demo Draft — For Educational Illustration Only");
                    TextArea area = new TextArea(c.generateBankFreezeLetter());
                    area.setEditable(false);
                    area.setPrefSize(560, 340);
                    letterDialog.getDialogPane().setContent(area);
                    letterDialog.showAndWait();
                });
                buttons.getChildren().add(freezeBtn);
            }

            card.getChildren().addAll(topRow, meta, statementLbl, evidenceBox, buttons);
            box.getChildren().add(card);
        }
        return box;
    }

    private VBox buildLiveTrackingView() {
        VBox box = new VBox(18);
        Label title = new Label("Live Stage-by-Stage PECA Inquiry Tracker (Demo)");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        box.getChildren().add(title);

        for (Complaint c : NcciaDatabase.getComplaints()) {
            if (!c.getCitizenEmail().equalsIgnoreCase(currentCitizen.getEmail())) continue;

            VBox card = UiStyleHelper.createCard();
            HBox head = new HBox(12);
            Label cid = new Label(c.getComplaintId() + " (" + c.getCrimeCategory() + ")");
            cid.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            head.getChildren().addAll(cid, sp, UiStyleHelper.createStatusBadge(c.isUrgent()));

            int stageNum = c.getStageNumber();
            ProgressBar pb = new ProgressBar(stageNum / 4.0);
            pb.setMaxWidth(Double.MAX_VALUE);
            pb.setPrefHeight(16);
            pb.setStyle("-fx-accent: " + (c.isUrgent() ? "#DC2626" : "#16A34A") + ";");

            HBox stagesRow = new HBox(10);
            stagesRow.getChildren().addAll(
                    stagePill("1. Initial Triage\n(" + (c.isUrgent() ? "24 Hours" : "24–48 Hours") + ")", stageNum >= 1),
                    stagePill("2. PECA Verification\n(~15 Days)", stageNum >= 2),
                    stagePill("3. Formal Inquiry\n(~45 Days)", stageNum >= 3),
                    stagePill("4. FIR & Forensics\n(90+ Days)", stageNum >= 4)
            );

            Label summary = new Label(
                    "Current Stage: " + c.getCurrentStage()
                  + "\nExpected Time in Current Stage: " + c.getCurrentStageTimeline()
                  + "\nExpected Total Resolution Timeline: " + c.getTotalExpectedTimeline()
                  + "\nDepartment Handover Trail:\n" + c.getHandoverHistory()
            );
            summary.setWrapText(true);
            summary.setStyle("-fx-font-size: 13px; -fx-text-fill: #1E293B;");

            card.getChildren().addAll(head, pb, stagesRow, summary);
            box.getChildren().add(card);
        }
        return box;
    }

    private VBox stagePill(String label, boolean active) {
        VBox pill = new VBox();
        pill.setPadding(new Insets(10));
        pill.setPrefWidth(220);
        pill.setStyle(active
                ? "-fx-background-color: #DCFCE7; -fx-border-color: #16A34A; -fx-border-radius: 8; -fx-background-radius: 8;"
                : "-fx-background-color: #F1F5F9; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-background-radius: 8;");
        Label l = new Label(label);
        l.setWrapText(true);
        l.setStyle(active ? "-fx-font-weight: bold; -fx-text-fill: #166534; -fx-font-size: 12px;"
                          : "-fx-text-fill: #64748B; -fx-font-size: 12px;");
        pill.getChildren().add(l);
        return pill;
    }

    private VBox buildCitizenNotificationsView() {
        VBox box = new VBox(14);
        Label title = new Label("System Messages & Inquiry Notices (Demo)");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        box.getChildren().add(title);

        for (SystemNotification n : NcciaDatabase.getNotifications()) {
            if (n.getRecipientEmail().equalsIgnoreCase("ALL")
                    || n.getRecipientEmail().equalsIgnoreCase(currentCitizen.getEmail())) {
                VBox card = UiStyleHelper.createCard();
                if (n.isUrgentAlert()) {
                    card.setStyle(card.getStyle() + "-fx-border-color: #DC2626; -fx-border-width: 0 0 0 5;");
                }
                Label h = new Label(n.getTitle() + "  •  " + n.getTimestamp());
                h.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
                Label m = new Label(n.getMessage());
                m.setWrapText(true);
                card.getChildren().addAll(h, m);
                box.getChildren().add(card);
            }
        }
        return box;
    }

    private VBox buildCitizenProfileView() {
        VBox box = new VBox(18);
        box.setPadding(new Insets(8));
        box.setFillWidth(true);

        Label title = new Label("Citizen Digital Identity Profile (Demo)");
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");

        if (currentCitizen == null) {
            Label warning = new Label("Your session has expired. Please log in again to view your profile.");
            warning.setWrapText(true);
            warning.setStyle("-fx-text-fill: #B91C1C; -fx-font-size: 14px; -fx-font-weight: bold;");
            box.getChildren().addAll(title, warning);
            return box;
        }

        VBox card = UiStyleHelper.createCard();
        card.setMaxWidth(Double.MAX_VALUE);
        Label cardHeading = new Label("Registered Account Information");
        cardHeading.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.GOV_GREEN + ";");

        GridPane details = new GridPane();
        details.setHgap(22);
        details.setVgap(16);
        details.setMaxWidth(Double.MAX_VALUE);
        ColumnConstraints labels = new ColumnConstraints();
        labels.setMinWidth(145);
        ColumnConstraints values = new ColumnConstraints();
        values.setHgrow(Priority.ALWAYS);
        values.setFillWidth(true);
        details.getColumnConstraints().addAll(labels, values);

        addProfileRow(details, 0, "Full Name", currentCitizen.getFullName());
        addProfileRow(details, 1, "CNIC Number", currentCitizen.getCnic());
        addProfileRow(details, 2, "Email Address", currentCitizen.getEmail());
        addProfileRow(details, 3, "Registered Phone", currentCitizen.getPhone());
        addProfileRow(details, 4, "Date of Birth", String.valueOf(currentCitizen.getDateOfBirth()));
        addProfileRow(details, 5, "Age", currentCitizen.getAge() + " years");
        addProfileRow(details, 6, "Residential Address", currentCitizen.getAddress());
        addProfileRow(details, 7, "Account Role", currentCitizen.getRoleTitle());

        Label note = new Label("These details are taken from the demo account used for this login session.");
        note.setWrapText(true);
        note.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        card.getChildren().addAll(cardHeading, new Separator(), details, note);
        box.getChildren().addAll(title, card);
        return box;
    }

    private void addProfileRow(GridPane grid, int row, String labelText, String valueText) {
        Label label = new Label(labelText + ":");
        label.setWrapText(true);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569; -fx-font-size: 13px;");
        Label value = new Label(valueText == null || valueText.isBlank() ? "Not provided" : valueText);
        value.setWrapText(true);
        value.setMaxWidth(Double.MAX_VALUE);
        value.setStyle("-fx-text-fill: " + UiStyleHelper.NAVY_DARK + "; -fx-font-size: 14px;");
        grid.add(label, 0, row);
        grid.add(value, 1, row);
    }

    private VBox buildCitizenSettingsView() {
        VBox box = new VBox(16);
        Label title = new Label("Account Security & Password Settings (Demo)");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        VBox card = UiStyleHelper.createCard();
        card.setMaxWidth(450);

        PasswordField newPass = new PasswordField();
        newPass.setPromptText("Enter New Password (min 6 characters)");
        Label msg = new Label();
        Button updateBtn = UiStyleHelper.primaryButton("Update Password", UiStyleHelper.GOV_GREEN);
        updateBtn.setOnAction(e -> {
            if (newPass.getText().length() >= 6) {
                currentCitizen.setPassword(newPass.getText());
                msg.setText("Password updated successfully!");
                msg.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold;");
            } else {
                msg.setText("Password must be at least 6 characters.");
                msg.setStyle("-fx-text-fill: #DC2626;");
            }
        });
        card.getChildren().addAll(new Label("Change Portal Password:"), newPass, updateBtn, msg);
        box.getChildren().addAll(title, card);
        return box;
    }

    // =========================================================================
    // 5. ADMIN COMMAND DASHBOARD (ALIGNED CHARTS, URGENT QUEUE, SYNDICATE GRAPH)
    // =========================================================================
    private void showAdminDashboard() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + UiStyleHelper.BG_LIGHT + ";");

        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(14, 28, 14, 28));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #06101F;");
        Label title = new Label(APP_NAME.toUpperCase() + " COMMAND APP (DEMO)  |  Officer: " + currentAdmin.getFullName()
                + " [" + currentAdmin.getStaffCode() + "]");
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label deptLbl = new Label(currentAdmin.getDepartment());
        deptLbl.setStyle("-fx-text-fill: " + UiStyleHelper.GOLD_ACCENT + "; -fx-font-weight: bold;");
        topBar.getChildren().addAll(title, sp, deptLbl);
        root.setTop(topBar);

        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(255);
        sidebar.setPadding(new Insets(22, 14, 22, 14));
        sidebar.setStyle("-fx-background-color: " + UiStyleHelper.NAVY_DARK + ";");

        Button btnAnalytics = sidebarButton("Analytics & Live Charts");
        Button btnAllCases = sidebarButton("All Complaints & Evidence");
        Button btnUrgentCases = sidebarButton("Urgent Harassment Queue");
        Button btnSyndicate = sidebarButton("Scam Syndicate Graph");
        Button btnCitizens = sidebarButton("Registered Citizens");
        Button btnSendNotice = sidebarButton("Send Notice to Citizen");
        Button btnAddAdmin = sidebarButton("+ Provision New Admin");

        Region sideSp = new Region();
        VBox.setVgrow(sideSp, Priority.ALWAYS);
        Button logoutBtn = UiStyleHelper.primaryButton("Logout System", UiStyleHelper.URGENT_RED);
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> showLandingPage());

        sidebar.getChildren().addAll(
                btnAnalytics, btnAllCases, btnUrgentCases, btnSyndicate,
                btnCitizens, btnSendNotice, btnAddAdmin, sideSp, logoutBtn
        );
        root.setLeft(wrapInScrollPane(sidebar, false));

        StackPane centerPane = new StackPane();
        centerPane.setPadding(new Insets(22));
        root.setCenter(centerPane);

        btnAnalytics.setOnAction(e -> setCenterWithFade(centerPane, buildAdminAnalyticsView()));
        btnAllCases.setOnAction(e -> setCenterWithFade(centerPane, buildAdminCasesView(false, centerPane)));
        btnUrgentCases.setOnAction(e -> setCenterWithFade(centerPane, buildAdminCasesView(true, centerPane)));
        btnSyndicate.setOnAction(e -> setCenterWithFade(centerPane, buildSyndicateGraphView()));
        btnCitizens.setOnAction(e -> setCenterWithFade(centerPane, buildRegisteredCitizensView()));
        btnSendNotice.setOnAction(e -> setCenterWithFade(centerPane, buildAdminSendNoticeView()));
        btnAddAdmin.setOnAction(e -> setCenterWithFade(centerPane, buildAddNewAdminView()));

        setCenterWithFade(centerPane, buildAdminAnalyticsView());
        setStageScene(root, 1280, 800);
    }

    private VBox buildAdminAnalyticsView() {
        VBox box = new VBox(20);
        box.setPadding(new Insets(8));
        box.setFillWidth(true);
        Label title = new Label(APP_NAME + " Cybercrime Analytics & Live Operations (Demo)");
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");

        List<Complaint> all = NcciaDatabase.getComplaints();
        long urgentCount = all.stream().filter(Complaint::isUrgent).count();
        long syndicateCount = all.stream().filter(c -> !c.getLinkedComplaintIds().isEmpty()).count();
        double totalLoss = all.stream().mapToDouble(Complaint::getFinancialLossPkr).sum();

        FlowPane kpis = new FlowPane();
        kpis.setHgap(14);
        kpis.setVgap(14);
        kpis.setPrefWrapLength(950);
        kpis.getChildren().addAll(
                createMetricCard("Total Complaints", String.valueOf(all.size()), UiStyleHelper.NAVY_DARK),
                createMetricCard("Urgent Harassment Cases", String.valueOf(urgentCount), UiStyleHelper.URGENT_RED),
                createMetricCard("Syndicate-Linked Cases", String.valueOf(syndicateCount), "#D97706"),
                createMetricCard("Reported Fraud (PKR)", String.format("%,.0f", totalLoss), UiStyleHelper.GOV_GREEN),
                createMetricCard("Registered Citizens", String.valueOf(NcciaDatabase.getCitizens().size()), "#2563EB")
        );

        GridPane chartsGrid = buildAlignedChartsSection(all);

        Label hint = new Label("Charts and totals are calculated from complaints registered in this demo session.");
        hint.setWrapText(true);
        hint.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        box.getChildren().addAll(title, kpis, chartsGrid, hint);
        return box;
    }

    private GridPane buildAlignedChartsSection(List<Complaint> all) {
        int harass = 0, fraud = 0, hack = 0, other = 0;
        for (Complaint c : all) {
            String cat = c.getCrimeCategory() == null ? "" : c.getCrimeCategory().toLowerCase();
            if (cat.contains("harassment") || cat.contains("blackmail")) harass++;
            else if (cat.contains("financial") || cat.contains("fraud")) fraud++;
            else if (cat.contains("hacking") || cat.contains("identity")) hack++;
            else other++;
        }

        PieChart pieChart = new PieChart(FXCollections.observableArrayList(
                new PieChart.Data("Harassment / Blackmail", harass),
                new PieChart.Data("Financial Fraud", fraud),
                new PieChart.Data("Hacking / Identity", hack),
                new PieChart.Data("Other Offenses", other)
        ));
        pieChart.setTitle("Complaints by Crime Category");
        pieChart.setLegendVisible(true);
        pieChart.setLabelsVisible(false);
        pieChart.setPrefHeight(360);
        pieChart.setMinHeight(320);
        pieChart.setMaxSize(Double.MAX_VALUE, 380);

        int s1 = 0, s2 = 0, s3 = 0, s4 = 0;
        for (Complaint c : all) {
            switch (c.getStageNumber()) {
                case 1: s1++; break;
                case 2: s2++; break;
                case 3: s3++; break;
                default: s4++; break;
            }
        }

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Stage");
        xAxis.setTickLabelRotation(0);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Cases");
        yAxis.setForceZeroInRange(true);
        yAxis.setTickUnit(1);
        yAxis.setMinorTickVisible(false);

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Cases by Investigation Stage");
        barChart.setLegendVisible(false);
        barChart.setAnimated(false);
        barChart.setCategoryGap(24);
        barChart.setBarGap(6);
        barChart.setPrefHeight(360);
        barChart.setMinHeight(320);
        barChart.setMaxSize(Double.MAX_VALUE, 380);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Cases");
        series.getData().addAll(
                new XYChart.Data<>("Triage", s1),
                new XYChart.Data<>("Verify", s2),
                new XYChart.Data<>("Inquiry", s3),
                new XYChart.Data<>("FIR", s4)
        );
        barChart.getData().add(series);

        GridPane chartsGrid = new GridPane();
        chartsGrid.setHgap(18);
        chartsGrid.setVgap(18);
        chartsGrid.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);
        c1.setFillWidth(true);

        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);
        c2.setFillWidth(true);

        RowConstraints r1 = new RowConstraints();
        r1.setVgrow(Priority.ALWAYS);
        r1.setFillHeight(true);

        chartsGrid.getColumnConstraints().addAll(c1, c2);
        chartsGrid.getRowConstraints().add(r1);

        VBox pieCard = UiStyleHelper.createCard();
        pieCard.setMaxWidth(Double.MAX_VALUE);
        pieCard.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(pieChart, Priority.ALWAYS);
        pieCard.getChildren().add(pieChart);

        VBox barCard = UiStyleHelper.createCard();
        barCard.setMaxWidth(Double.MAX_VALUE);
        barCard.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(barChart, Priority.ALWAYS);
        barCard.getChildren().add(barChart);

        chartsGrid.add(pieCard, 0, 0);
        chartsGrid.add(barCard, 1, 0);
        return chartsGrid;
    }

    private VBox buildAdminCasesView(boolean urgentOnly, StackPane centerPane) {
        VBox box = new VBox(16);
        Label title = new Label(urgentOnly
                ? "URGENT INQUIRY QUEUE (Online Harassment & Blackmail Priority)"
                : "All Citizen Complaints — Stage Control, Department Handover & Evidence");
        title.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        box.getChildren().add(title);

        for (Complaint c : NcciaDatabase.getComplaints()) {
            if (urgentOnly && !c.isUrgent()) continue;

            VBox card = UiStyleHelper.createCard();
            HBox top = new HBox(12);
            top.setAlignment(Pos.CENTER_LEFT);
            Label head = new Label(c.getComplaintId() + " | " + c.getCitizenName() + " (" + c.getCitizenPhone() + ")");
            head.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            top.getChildren().addAll(head, sp, UiStyleHelper.createStatusBadge(c.isUrgent()));

            Label details = new Label(
                    "Category: " + c.getCrimeCategory() + "  |  Platform: " + c.getPlatform()
                  + "  |  Suspect: " + c.getSuspectIdentifier()
                  + "\nAssigned Department: " + c.getAssignedDepartment()
                  + "\nCurrent Stage: " + c.getCurrentStage() + " (" + c.getCurrentStageTimeline() + ")"
                  + "\nStatement: " + c.getDescription()
            );
            details.setWrapText(true);

            HBox evRow = new HBox(12);
            evRow.setAlignment(Pos.CENTER_LEFT);
            Label evLbl = new Label("Evidence: " + c.getEvidence().getFileName()
                    + "  |  SHA-256 Seal: " + c.getEvidence().getSha256Seal());
            evLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E40AF; -fx-font-size: 12px;");
            evRow.getChildren().add(evLbl);
            if (!c.getEvidence().getFilePath().isEmpty()) {
                try {
                    File f = new File(c.getEvidence().getFilePath());
                    if (f.exists()) {
                        evRow.getChildren().add(new ImageView(new Image(f.toURI().toString(), 95, 70, true, true)));
                    }
                } catch (Exception ignored) {}
            }

            HBox controls = new HBox(10);
            controls.setAlignment(Pos.CENTER_LEFT);

            ComboBox<String> stageSelector = new ComboBox<>(FXCollections.observableArrayList(
                    Complaint.STAGE_1, Complaint.STAGE_2, Complaint.STAGE_3, Complaint.STAGE_4
            ));
            stageSelector.setValue(c.getCurrentStage());

            ComboBox<String> deptSelector = new ComboBox<>(FXCollections.observableArrayList(
                    "Cyber Harassment & Women Protection Wing",
                    "Financial Cyber Crime & Banking Liaison Unit",
                    "Digital Forensics & Account Recovery Cell",
                    "Special Prosecution & Cyber Court Cell"
            ));
            deptSelector.setValue(c.getAssignedDepartment());

            Button updateCaseBtn = UiStyleHelper.primaryButton("Save Stage & Handover", UiStyleHelper.GOV_GREEN);
            updateCaseBtn.setOnAction(e -> {
                c.setCurrentStage(stageSelector.getValue());
                if (!deptSelector.getValue().equals(c.getAssignedDepartment())) {
                    c.handoverToDepartment(deptSelector.getValue());
                }
                c.setOfficerRemarks("Updated by " + currentAdmin.getFullName() + " (" + currentAdmin.getStaffCode() + ") to " + c.getCurrentStage());
                String nTitle = "Case Update: " + c.getComplaintId();
                String nBody = "Your case is now in '" + c.getCurrentStage() + "' (" + c.getCurrentStageTimeline()
                        + ") under " + c.getAssignedDepartment() + ".";
                NcciaDatabase.getNotifications().add(0, new SystemNotification(
                        c.getCitizenEmail(), nTitle, nBody, c.isUrgent()
                ));
                triggerLaptopNotification(nTitle, nBody, c.isUrgent());
                setCenterWithFade(centerPane, buildAdminCasesView(urgentOnly, centerPane));
            });

            controls.getChildren().addAll(new Label("Stage:"), stageSelector, new Label("Handover Wing:"), deptSelector, updateCaseBtn);

            card.getChildren().addAll(top, details, evRow, controls);
            box.getChildren().add(card);
        }
        return box;
    }

    private VBox buildSyndicateGraphView() {
        VBox box = new VBox(16);
        Label title = new Label("Scam Network & Syndicate Graph Detector (Demo)");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        Label sub = new Label("Visualizes linked suspect identifiers across simulated complaints.");
        sub.setWrapText(true);

        VBox graphCard = UiStyleHelper.createCard();
        Canvas canvas = new Canvas(880, 320);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.web("#0A192F"));
        gc.fillRoundRect(0, 0, 880, 320, 14, 14);

        String targetHub = "+923009876543";
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(3);
        gc.strokeLine(440, 160, 180, 85);
        gc.strokeLine(440, 160, 700, 85);
        gc.strokeLine(440, 160, 440, 275);

        gc.setFill(Color.web("#DC2626"));
        gc.fillOval(375, 115, 130, 90);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 12));
        gc.fillText("SUSPECT HUB", 398, 155);
        gc.fillText(targetHub, 390, 173);

        drawGraphNode(gc, 95, 45, "DEMO-2026-1041", "Ayesha (PKR 45,000)");
        drawGraphNode(gc, 615, 45, "DEMO-2026-1042", "Usman (PKR 28,500)");
        drawGraphNode(gc, 355, 240, "SYNDICATE ALERT", "2+ Linked Victims");

        graphCard.getChildren().add(wrapInScrollPane(canvas, false));

        VBox listCard = UiStyleHelper.createCard();
        Label listTitle = new Label("Detected Cross-Complaint Syndicate Matches:");
        listTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
        listCard.getChildren().add(listTitle);

        for (Complaint c : NcciaDatabase.getComplaints()) {
            if (!c.getLinkedComplaintIds().isEmpty()) {
                Label item = new Label("• " + c.getComplaintId() + " (" + c.getCitizenName() + ") shares suspect target ["
                        + c.getSuspectIdentifier() + "] with: " + c.getLinkedComplaintIds());
                item.setStyle("-fx-text-fill: #B91C1C; -fx-font-weight: bold;");
                listCard.getChildren().add(item);
            }
        }

        box.getChildren().addAll(title, sub, graphCard, listCard);
        return box;
    }

    private void drawGraphNode(GraphicsContext gc, double x, double y, String line1, String line2) {
        gc.setFill(Color.web("#198754"));
        gc.fillRoundRect(x, y, 170, 62, 12, 12);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 12));
        gc.fillText(line1, x + 14, y + 25);
        gc.setFont(Font.font("System", 11));
        gc.fillText(line2, x + 14, y + 44);
    }

    private VBox buildRegisteredCitizensView() {
        VBox box = new VBox(14);
        box.setPadding(new Insets(8));
        box.setFillWidth(true);
        Label title = new Label("Registered Citizens Directory (Demo)");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + UiStyleHelper.NAVY_DARK + ";");
        Label countLabel = new Label();
        countLabel.setStyle("-fx-text-fill: #475569; -fx-font-weight: bold;");

        TextField search = new TextField();
        search.setPromptText("Search by name, CNIC, email, or phone...");
        search.setMaxWidth(Double.MAX_VALUE);

        TableView<CitizenUser> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No citizens are registered in this application session yet."));
        table.setPrefHeight(520);
        table.setMinHeight(300);

        TableColumn<CitizenUser, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().getFullName()));
        TableColumn<CitizenUser, String> cnicCol = new TableColumn<>("CNIC");
        cnicCol.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().getCnic()));
        TableColumn<CitizenUser, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().getEmail()));
        TableColumn<CitizenUser, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().getPhone()));
        TableColumn<CitizenUser, String> dobCol = new TableColumn<>("Date of Birth");
        dobCol.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(String.valueOf(v.getValue().getDateOfBirth())));
        TableColumn<CitizenUser, String> addressCol = new TableColumn<>("Address");
        addressCol.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().getAddress()));
        table.getColumns().addAll(nameCol, cnicCol, emailCol, phoneCol, dobCol, addressCol);

        javafx.collections.ObservableList<CitizenUser> allCitizens = FXCollections.observableArrayList(NcciaDatabase.getCitizens());
        javafx.collections.transformation.FilteredList<CitizenUser> filtered =
                new javafx.collections.transformation.FilteredList<>(allCitizens, p -> true);
        search.textProperty().addListener((obs, oldValue, newValue) -> {
            String q = newValue == null ? "" : newValue.trim().toLowerCase();
            filtered.setPredicate(u -> q.isEmpty()
                    || safeText(u.getFullName()).contains(q)
                    || safeText(u.getCnic()).contains(q)
                    || safeText(u.getEmail()).contains(q)
                    || safeText(u.getPhone()).contains(q));
        });
        table.setItems(filtered);
        countLabel.textProperty().bind(javafx.beans.binding.Bindings.size(filtered).asString("Showing %d registered citizen(s)"));

        Label note = new Label(HUB_DISCLAIMER + " Accounts are held in memory while the program is running.");
        note.setWrapText(true);
        note.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        box.getChildren().addAll(title, countLabel, search, table, note);
        return box;
    }

    private String safeText(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    private VBox buildAdminSendNoticeView() {
        VBox box = new VBox(14);
        Label title = new Label("Send Demo Notice / Message to Citizen");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        VBox card = UiStyleHelper.createCard();
        card.setMaxWidth(550);
        TextField emailTarget = new TextField();
        emailTarget.setPromptText("Recipient citizen email (or 'ALL')");
        TextField noticeTitle = new TextField();
        noticeTitle.setPromptText("Notice Subject (e.g. Forensics Statement Required)");
        TextArea noticeBody = new TextArea();
        noticeBody.setPromptText("Write message for the citizen's notification inbox...");
        noticeBody.setPrefRowCount(4);
        Label status = new Label();

        Button sendBtn = UiStyleHelper.primaryButton("Dispatch Desktop Notice", UiStyleHelper.NAVY_DARK);
        sendBtn.setOnAction(e -> {
            String target = emailTarget.getText().trim().isEmpty() ? "ALL" : emailTarget.getText().trim();
            String subj = noticeTitle.getText().trim().isEmpty() ? APP_NAME + " Notice" : noticeTitle.getText().trim();
            String msg = noticeBody.getText().trim().isEmpty() ? "New update from Admin Portal." : noticeBody.getText().trim();
            NcciaDatabase.getNotifications().add(0, new SystemNotification(
                    target, subj, msg, false
            ));
            triggerLaptopNotification(subj + " (" + target + ")", msg, false);
            status.setText("Desktop notice dispatched for " + target + "!");
            status.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold;");
        });

        card.getChildren().addAll(
                new Label("Recipient Citizen Email (or 'ALL'):"), emailTarget,
                new Label("Subject:"), noticeTitle,
                new Label("Message:"), noticeBody,
                sendBtn, status
        );
        box.getChildren().addAll(title, card);
        return box;
    }

    private void triggerLaptopNotification(String title, String message, boolean urgent) {
        Platform.runLater(() -> {
            try {
                Stage toastStage = new Stage(StageStyle.TRANSPARENT);
                toastStage.setAlwaysOnTop(true);
                toastStage.setTitle(APP_NAME + " Notification");

                VBox banner = new VBox(6);
                banner.setPadding(new Insets(14, 18, 14, 18));
                banner.setPrefWidth(360);
                String accent = urgent ? UiStyleHelper.URGENT_RED : UiStyleHelper.GOV_GREEN;
                banner.setStyle("-fx-background-color: " + UiStyleHelper.NAVY_DARK + "; "
                        + "-fx-background-radius: 12; -fx-border-color: " + accent + "; "
                        + "-fx-border-width: 0 0 0 5; -fx-border-radius: 12; "
                        + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 16, 0, 0, 4);");

                HBox topRow = new HBox(8);
                topRow.setAlignment(Pos.CENTER_LEFT);
                Label appTag = new Label(APP_NAME.toUpperCase() + (urgent ? " • URGENT" : " • NOTICE"));
                appTag.setStyle("-fx-text-fill: " + UiStyleHelper.GOLD_ACCENT + "; -fx-font-size: 11px; -fx-font-weight: bold;");
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                Button closeBtn = new Button("✕");
                closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #CBD5E1; -fx-font-size: 12px; -fx-cursor: hand;");
                closeBtn.setOnAction(ev -> toastStage.close());
                topRow.getChildren().addAll(appTag, sp, closeBtn);

                Label headLbl = new Label(title);
                headLbl.setWrapText(true);
                headLbl.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

                Label bodyLbl = new Label(message);
                bodyLbl.setWrapText(true);
                bodyLbl.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 12px;");

                banner.getChildren().addAll(topRow, headLbl, bodyLbl);

                Scene toastScene = new Scene(banner);
                toastScene.setFill(Color.TRANSPARENT);
                toastStage.setScene(toastScene);

                Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
                toastStage.setX(bounds.getMaxX() - 384);
                toastStage.setY(bounds.getMaxY() - 150);
                toastStage.show();

                PauseTransition hold = new PauseTransition(Duration.seconds(5.5));
                hold.setOnFinished(ev -> {
                    FadeTransition fadeOut = new FadeTransition(Duration.millis(350), banner);
                    fadeOut.setFromValue(1.0);
                    fadeOut.setToValue(0.0);
                    fadeOut.setOnFinished(done -> toastStage.close());
                    fadeOut.play();
                });
                hold.play();
            } catch (Exception ex) {
                Alert alert = new Alert(urgent ? Alert.AlertType.WARNING : Alert.AlertType.INFORMATION);
                alert.setTitle(APP_NAME + " Notification");
                alert.setHeaderText(title);
                alert.setContentText(message);
                alert.show();
            }
        });
    }

    private VBox buildAddNewAdminView() {
        VBox box = new VBox(14);
        Label title = new Label("Provision New Demo Admin Officer");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label sub = new Label("Restricted Action: Authorized by " + currentAdmin.getFullName() + " (" + currentAdmin.getStaffCode() + ")");
        sub.setStyle("-fx-text-fill: #64748B;");

        VBox card = UiStyleHelper.createCard();
        card.setMaxWidth(520);

        TextField nameField = new TextField();
        nameField.setPromptText("Officer Full Name");
        TextField emailField = new TextField();
        emailField.setPromptText("Demo Email (e.g. sara.io@cybershield-pk.edu)");
        TextField staffCodeField = new TextField();
        staffCodeField.setPromptText("Unique Staff Code (e.g. NCCIA-905)");
        TextField phoneField = new TextField();
        phoneField.setPromptText("+923001234567");
        ComboBox<String> deptBox = new ComboBox<>(FXCollections.observableArrayList(
                "Cyber Harassment & Women Protection Wing",
                "Financial Cyber Crime & Banking Liaison Unit",
                "Digital Forensics & Account Recovery Cell"
        ));
        deptBox.setValue("Digital Forensics & Account Recovery Cell");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Assign Temporary Password");
        Label status = new Label();

        Button addBtn = UiStyleHelper.primaryButton("Authorize & Create Admin Account", UiStyleHelper.GOV_GREEN);
        addBtn.setOnAction(e -> {
            if (nameField.getText().isEmpty() || emailField.getText().isEmpty()
                    || staffCodeField.getText().isEmpty() || passField.getText().length() < 6) {
                status.setText("All fields are required (password min 6 chars).");
                status.setStyle("-fx-text-fill: #DC2626;");
                return;
            }
            AdminOfficer newOfficer = new AdminOfficer(
                    nameField.getText().trim(), emailField.getText().trim(), passField.getText(),
                    phoneField.getText().trim(), staffCodeField.getText().trim(),
                    deptBox.getValue(), "Investigation Officer (Demo)"
            );
            NcciaDatabase.addAdmin(newOfficer);
            status.setText("New Admin Officer " + newOfficer.getFullName() + " [" + newOfficer.getStaffCode() + "] activated!");
            status.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold;");
        });

        card.getChildren().addAll(
                new Label("Officer Name:"), nameField,
                new Label("Demo Email:"), emailField,
                new Label("Unique Staff Code:"), staffCodeField,
                new Label("Phone:"), phoneField,
                new Label("Assigned Department:"), deptBox,
                new Label("Initial Password:"), passField,
                addBtn, status
        );
        box.getChildren().addAll(title, sub, card);
        return box;
    }

    private VBox createMetricCard(String label, String value, String color) {
        VBox card = UiStyleHelper.createCard();
        card.setPrefWidth(245);
        card.setStyle(card.getStyle() + "-fx-border-color: " + color + "; -fx-border-width: 0 0 4 0;");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B; -fx-font-weight: bold;");
        card.getChildren().addAll(v, l);
        return card;
    }

    private void saveTextToFile(String defaultName, String content) {
        FileChooser fc = new FileChooser();
        fc.setInitialFileName(defaultName);
        File file = fc.showSaveDialog(primaryStage);
        if (file != null) {
            try (PrintWriter out = new PrintWriter(file)) {
                out.println(content);
            } catch (Exception ignored) {}
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

// -----------------------------------------------------------------------------
// Supporting classes included in this same source file.
// -----------------------------------------------------------------------------

class CitizenUser {
    private final String fullName, email, phone, cnic, address;
    private String password;
    private final LocalDate dateOfBirth;

    public CitizenUser(String fullName, String email, String password, String phone,
                       String cnic, String address, LocalDate dateOfBirth) {
        this.fullName = fullName; this.email = email; this.password = password;
        this.phone = phone; this.cnic = cnic; this.address = address;
        this.dateOfBirth = dateOfBirth;
    }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public String getCnic() { return cnic; }
    public String getAddress() { return address; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public int getAge() { return dateOfBirth == null ? 0 : Period.between(dateOfBirth, LocalDate.now()).getYears(); }
    public String getRoleTitle() { return "Registered Citizen (Student Demo)"; }
}

class AdminOfficer {
    private final String fullName, email, phone, staffCode, department, designation;
    private final String password;
    public AdminOfficer(String fullName, String email, String password, String phone,
                        String staffCode, String department, String designation) {
        this.fullName=fullName; this.email=email; this.password=password; this.phone=phone;
        this.staffCode=staffCode; this.department=department; this.designation=designation;
    }
    public String getFullName(){ return fullName; }
    public String getEmail(){ return email; }
    public String getPassword(){ return password; }
    public String getPhone(){ return phone; }
    public String getStaffCode(){ return staffCode; }
    public String getDepartment(){ return department; }
    public String getDesignation(){ return designation; }
}

class EvidenceRecord {
    private final String fileName, filePath, sha256Seal, custodyLog;
    public EvidenceRecord(File file) {
        if (file == null) {
            fileName = "No file attached"; filePath = ""; sha256Seal = "NOT PROVIDED";
            custodyLog = "No evidence file was attached.";
        } else {
            fileName = file.getName(); filePath = file.getAbsolutePath();
            sha256Seal = hash(file);
            custodyLog = "File selected by reporting user; hash calculated at submission.";
        }
    }
    private String hash(File file) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file.toPath()));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) { return "HASH_UNAVAILABLE"; }
    }
    public String getFileName(){ return fileName; }
    public String getFilePath(){ return filePath; }
    public String getSha256Seal(){ return sha256Seal; }
    public String getCustodyLog(){ return custodyLog; }
}

class SystemNotification {
    private final String recipientEmail, title, message, timestamp;
    private final boolean urgentAlert;
    public SystemNotification(String recipientEmail, String title, String message, boolean urgentAlert) {
        this.recipientEmail=recipientEmail; this.title=title; this.message=message;
        this.urgentAlert=urgentAlert;
        this.timestamp=LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    public String getRecipientEmail(){ return recipientEmail; }
    public String getTitle(){ return title; }
    public String getMessage(){ return message; }
    public String getTimestamp(){ return timestamp; }
    public boolean isUrgentAlert(){ return urgentAlert; }
}

class Complaint {
    public static final String STAGE_1 = "Initial Triage";
    public static final String STAGE_2 = "PECA Verification";
    public static final String STAGE_3 = "Formal Inquiry";
    public static final String STAGE_4 = "FIR & Forensics";

    private final String complaintId, citizenName, citizenEmail, citizenCnic, citizenPhone;
    private final String crimeCategory, platform, suspectIdentifier, incidentDate, description;
    private final EvidenceRecord evidence;
    private final double financialLossPkr;
    private String currentStage = STAGE_1, assignedDepartment, officerRemarks = "";
    private final List<String> handovers = new ArrayList<>();
    private final List<String> linkedComplaintIds = new ArrayList<>();

    public Complaint(String citizenName, String citizenEmail, String citizenCnic, String citizenPhone,
                     String crimeCategory, String platform, String suspectIdentifier, double financialLossPkr,
                     String incidentDate, String description, EvidenceRecord evidence) {
        this.complaintId = "DEMO-" + java.time.Year.now().getValue() + "-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.citizenName=citizenName; this.citizenEmail=citizenEmail; this.citizenCnic=citizenCnic;
        this.citizenPhone=citizenPhone; this.crimeCategory=crimeCategory; this.platform=platform;
        this.suspectIdentifier=suspectIdentifier == null ? "" : suspectIdentifier;
        this.financialLossPkr=Math.max(0, financialLossPkr); this.incidentDate=incidentDate;
        this.description=description; this.evidence=evidence == null ? new EvidenceRecord(null) : evidence;
        String c = crimeCategory == null ? "" : crimeCategory.toLowerCase();
        this.assignedDepartment = c.contains("financial")
            ? "Financial Cyber Crime & Banking Liaison Unit"
            : c.contains("harass") ? "Cyber Harassment & Women Protection Wing"
            : "Digital Forensics & Account Recovery Cell";
        handovers.add("Assigned to " + assignedDepartment);
    }
    public String getComplaintId(){ return complaintId; }
    public String getCitizenName(){ return citizenName; }
    public String getCitizenEmail(){ return citizenEmail; }
    public String getCitizenCnic(){ return citizenCnic; }
    public String getCitizenPhone(){ return citizenPhone; }
    public String getCrimeCategory(){ return crimeCategory; }
    public String getPlatform(){ return platform; }
    public String getSuspectIdentifier(){ return suspectIdentifier; }
    public double getFinancialLossPkr(){ return financialLossPkr; }
    public String getIncidentDate(){ return incidentDate; }
    public String getDescription(){ return description; }
    public EvidenceRecord getEvidence(){ return evidence; }
    public String getAssignedDepartment(){ return assignedDepartment; }
    public String getCurrentStage(){ return currentStage; }
    public void setCurrentStage(String value){ if (value != null) currentStage=value; }
    public String getOfficerRemarks(){ return officerRemarks; }
    public void setOfficerRemarks(String value){ officerRemarks=value == null ? "" : value; }
    public boolean isUrgent(){
        String c = crimeCategory == null ? "" : crimeCategory.toLowerCase();
        return c.contains("harass") || c.contains("blackmail") || c.contains("threat");
    }
    public int getStageNumber(){
        if (STAGE_4.equals(currentStage)) return 4;
        if (STAGE_3.equals(currentStage)) return 3;
        if (STAGE_2.equals(currentStage)) return 2;
        return 1;
    }
    public String getCurrentStageTimeline(){
        switch (getStageNumber()) {
            case 2: return "Approximately 15 days (indicative)";
            case 3: return "Approximately 45 days (indicative)";
            case 4: return "90+ days (indicative)";
            default: return isUrgent() ? "Priority triage target: 24 hours" : "Initial triage: 24–48 hours";
        }
    }
    public String getTotalExpectedTimeline(){ return "Varies by evidence, jurisdiction and case complexity; estimates are not guarantees."; }
    public String getHandoverHistory(){ return String.join("\n", handovers); }
    public void handoverToDepartment(String department){
        if (department != null && !department.isBlank() && !department.equals(assignedDepartment)) {
            assignedDepartment=department; handovers.add("Transferred to " + department);
        }
    }
    public List<String> getLinkedComplaintIds(){ return linkedComplaintIds; }
    public String generateBankFreezeLetter(){
        return "STUDENT DEMO DRAFT — REQUEST FOR REVIEW OF SUSPECTED FRAUD TRANSACTION\n\n"
             + "To: Bank Fraud / Dispute Resolution Department\n"
             + "Reference: " + complaintId + "\n"
             + "Reporting citizen: " + citizenName + "\n"
             + "Reported amount: PKR " + String.format("%,.2f", financialLossPkr) + "\n\n"
             + "Please review the reported transaction and advise the customer on the bank's official dispute process. "
             + "Student Demo Project Disclaimer: This generated draft is for academic demonstration only and is not an official order.";
    }
}

final class UiStyleHelper {
    private UiStyleHelper() {}
    public static final String BG_LIGHT="#F1F5F9", NAVY_DARK="#0A192F", NAVY_MID="#10243D";
    public static final String GOLD_ACCENT="#D4AF37", EMERALD="#059669", GOV_GREEN="#0F7A45", URGENT_RED="#DC2626";
    public static VBox createCard(){
        VBox box=new VBox(12); box.setStyle("-fx-background-color: white; -fx-background-radius: 12; "
            + "-fx-border-color: #E2E8F0; -fx-border-radius: 12; -fx-padding: 18; "
            + "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.08), 12, 0, 0, 3);");
        return box;
    }
    public static Button primaryButton(String text,String color){
        Button b=new Button(text); b.setStyle("-fx-background-color: "+color+"; -fx-text-fill: white; "
            + "-fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 10 16; -fx-cursor: hand;");
        return b;
    }
    public static Button outlineButton(String text,String color){
        Button b=new Button(text); b.setStyle("-fx-background-color: transparent; -fx-text-fill: "+color+"; "
            + "-fx-border-color: "+color+"; -fx-border-radius: 7; -fx-background-radius: 7; "
            + "-fx-font-weight: bold; -fx-padding: 9 14; -fx-cursor: hand;");
        return b;
    }
    public static Label createStatusBadge(boolean urgent){
        Label l=new Label(urgent ? "URGENT" : "STANDARD");
        l.setStyle("-fx-background-color: "+(urgent?"#FEE2E2":"#DCFCE7")+"; -fx-text-fill: "
            +(urgent?"#991B1B":"#166534")+"; -fx-font-weight: bold; -fx-padding: 5 10; -fx-background-radius: 12;");
        return l;
    }
    public static void playFadeIn(Node node){
        FadeTransition ft=new FadeTransition(Duration.millis(220),node); ft.setFromValue(0); ft.setToValue(1); ft.play();
    }
}

final class NcciaDatabase {
    private static final List<CitizenUser> CITIZENS = new ArrayList<>();
    private static final List<AdminOfficer> ADMINS = new ArrayList<>();
    private static final List<Complaint> COMPLAINTS = new ArrayList<>();
    private static final List<SystemNotification> NOTIFICATIONS = new ArrayList<>();
    static {
        ADMINS.add(new AdminOfficer("Demo Administrator","admin@nccia.gov.pk","Admin@123",
            "+920000000000","NCCIA-901","Digital Forensics & Account Recovery Cell","Administrator (Demo)"));
        CITIZENS.add(new CitizenUser("Demo Citizen","ayesha@gmail.com","User@123",
            "+923001234567","3740512345678","Demo address — student project sample",
            java.time.LocalDate.of(2000,1,1)));
    }
    private NcciaDatabase(){}
    public static synchronized CitizenUser authenticateCitizen(String email,String password){
        return CITIZENS.stream().filter(u -> u.getEmail().equalsIgnoreCase(safe(email))
            && u.getPassword().equals(password)).findFirst().orElse(null);
    }
    public static synchronized AdminOfficer authenticateAdmin(String email,String password,String code){
        return ADMINS.stream().filter(a -> a.getEmail().equalsIgnoreCase(safe(email))
            && a.getPassword().equals(password) && a.getStaffCode().equalsIgnoreCase(safe(code)))
            .findFirst().orElse(null);
    }
    public static synchronized boolean emailExists(String email){
        return CITIZENS.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(safe(email)));
    }
    public static synchronized void addCitizen(CitizenUser user){ if(user!=null) CITIZENS.add(user); }
    public static synchronized void addAdmin(AdminOfficer admin){ if(admin!=null) ADMINS.add(admin); }
    public static synchronized void addComplaint(Complaint complaint){ if(complaint!=null) COMPLAINTS.add(0,complaint); }
    public static synchronized List<CitizenUser> getCitizens(){ return CITIZENS; }
    public static synchronized List<Complaint> getComplaints(){ return COMPLAINTS; }
    public static synchronized List<SystemNotification> getNotifications(){ return NOTIFICATIONS; }
    public static String checkThreatDatabase(String value){
        if(value==null || value.isBlank()) return "Enter a phone number, account identifier, or URL to check.";
        return "UNVERIFIED (DEMO): This student project has no connection to an authoritative threat database. "
             + "Do not treat this result as a safety clearance; independently verify through official channels.";
    }
    private static String safe(String s){ return s==null?"":s.trim(); }
}