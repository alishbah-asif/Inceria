
import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.*;
import javafx.beans.property.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import java.util.*;
import java.util.List;
import java.util.function.*;


// THEME MANAGER — global singleton; once set, applies to all windows

class ThemeManager {
    private static boolean darkMode = true;
    private static final List<Runnable> listeners = new ArrayList<>();

    public static boolean isDark() { return darkMode; }

    public static void toggle() {
        darkMode = !darkMode;
        for (Runnable r : new ArrayList<>(listeners)) r.run();
    }

    public static void addListener(Runnable r) { listeners.add(r); }
    public static void removeListener(Runnable r) { listeners.remove(r); }

    //  Colours 
    public static Color bg()        { return darkMode ? Color.web("#0F172A") : Color.web("#f0f4ff"); }
    public static Color panel()     { return darkMode ? Color.web("#1E293B") : Color.web("#e2e8f8"); }
    public static Color card()      { return darkMode ? Color.web("#1c253e") : Color.web("#f8f8f8"); }
    public static Color field()     { return darkMode ? Color.web("#101628") : Color.web("#ffffff"); }
    public static Color textPrim()  { return darkMode ? Color.web("#f0f5ff") : Color.web("#0d111e"); }
    public static Color textSec()   { return darkMode ? Color.web("#94a3b8") : Color.web("#334155"); }
    public static Color textMuted() { return darkMode ? Color.web("#475569") : Color.web("#94a3b8"); }
    public static Color border()    { return darkMode ? Color.web("#283755") : Color.web("#b0bcd8"); }
    public static Color accentRed()    { return Color.web("#dc2626"); }
    public static Color accentBlue()   { return Color.web("#2563eb"); }
    public static Color accentTeal()   { return Color.web("#14b8a6"); }
    public static Color accentPurple() { return Color.web("#7c3aed"); }
    public static Color accentOrange() { return Color.web("#ea7c14"); }
    public static Color softOrange() { return Color.web("#ea7c14"); }
    public static Color success()      { return Color.web("#22c55e"); }

    public static String bgCss()    { return toHex(bg()); }
    public static String toHex(Color c) {
        return String.format("#%02x%02x%02x",
            (int)(c.getRed()*255),(int)(c.getGreen()*255),(int)(c.getBlue()*255));
    }

    public static String rootStyle() {
        return "-fx-background-color:" + bgCss() + ";";
    }
    public static String panelStyle() {
        return "-fx-background-color:" + toHex(panel()) + ";";
    }
    public static String cardStyle() {
        return "-fx-background-color:" + toHex(card()) + ";" +
               "-fx-border-color:" + toHex(border()) + ";" +
               "-fx-border-radius:8;" + "-fx-background-radius:8;";
    }
    public static String fieldStyle() {
        return "-fx-background-color:" + toHex(field()) + ";" +
               "-fx-text-fill:" + toHex(textPrim()) + ";" +
               "-fx-border-color:" + toHex(border()) + ";" +
               "-fx-border-radius:6;" + "-fx-background-radius:6;" +
               "-fx-padding:8 12;";
    }
    public static String labelStyle(Color c) { return "-fx-text-fill:" + toHex(c) + ";"; }
    public static String btnStyle(Color bg) {
        return "-fx-background-color:" + toHex(bg) + ";" +
               "-fx-text-fill:#f0f5ff;" +
               "-fx-background-radius:8;" +
               "-fx-font-weight:bold;" +
               "-fx-padding:8 18;" +
               "-fx-cursor:hand;";
    }
    public static String sideBtn() {
        return "-fx-background-color:" + toHex(card()) + ";" +
               "-fx-text-fill:" + toHex(textPrim()) + ";" +
               "-fx-border-color:" + toHex(border()) + ";" +
               "-fx-border-radius:6;" + "-fx-background-radius:6;" +
               "-fx-padding:8 10;" + "-fx-cursor:hand;" +
               "-fx-font-size:12;" + "-fx-alignment:CENTER-LEFT;";
    }
    public static String sideBtnHover() {
        return "-fx-background-color:" + toHex(bg()) + ";" +
               "-fx-text-fill:" + toHex(textPrim()) + ";" +
               "-fx-border-color:" + toHex(softOrange()) + ";" +
               "-fx-border-radius:6;" + "-fx-background-radius:6;" +
               "-fx-padding:8 10;" + "-fx-cursor:hand;" +
               "-fx-font-size:12;" + "-fx-alignment:CENTER-LEFT;";
    }
    //Admin sidebar hover uses soft orange border glow
    public static String sideBtnHoverAdmin() {
        return "-fx-background-color:" + toHex(bg()) + ";" +
               "-fx-text-fill:" + toHex(softOrange()) + ";" +
               "-fx-border-color:" + toHex(softOrange()) + ";" +
               "-fx-border-radius:6;" + "-fx-background-radius:6;" +
               "-fx-padding:8 10;" + "-fx-cursor:hand;" +
               "-fx-font-size:12;" + "-fx-alignment:CENTER-LEFT;" +
               "-fx-effect:dropshadow(gaussian,#ea7c1460,8,0.2,0,2);";
    }
    // Team sidebar hover uses soft blue border glow
    public static String sideBtnHoverTeam() {
        return "-fx-background-color:" + toHex(bg()) + ";" +
               "-fx-text-fill:#93c5fd;" +
               "-fx-border-color:#3b82f6;" +
               "-fx-border-radius:6;" + "-fx-background-radius:6;" +
               "-fx-padding:8 10;" + "-fx-cursor:hand;" +
               "-fx-font-size:12;" + "-fx-alignment:CENTER-LEFT;" +
               "-fx-effect:dropshadow(gaussian,#2563eb60,8,0.2,0,2);";
    }
    public static String tableStyle() {
        return "-fx-background-color:" + toHex(panel()) + ";" +
               "-fx-text-fill:" + toHex(textPrim()) + ";" +
               "-fx-control-inner-background:" + toHex(panel()) + ";";
    }
}


// UI HELPER FACTORY

class FX {
    static Button btn(String text, Color bg) {
        Button b = new Button(text);
        b.setStyle(ThemeManager.btnStyle(bg));
        b.setMinWidth(140);
        b.setOnMouseEntered(e -> b.setStyle(ThemeManager.btnStyle(bg.brighter())));
        b.setOnMouseExited(e  -> b.setStyle(ThemeManager.btnStyle(bg)));
        addClickAnim(b);
        ThemeManager.addListener(() -> b.setStyle(ThemeManager.btnStyle(bg)));
        return b;
    }

    static void addClickAnim(Button b) {
        ScaleTransition st = new ScaleTransition(Duration.millis(80), b);
        b.setOnMousePressed(e  -> { st.setToX(0.95); st.setToY(0.95); st.playFromStart(); });
        b.setOnMouseReleased(e -> { st.setToX(1.00); st.setToY(1.00); st.playFromStart(); });
    }

    // Admin sidebar button ,orange hover
    static Button sideBtnAdmin(String text) {
        Button b = new Button(text);
        b.setStyle(ThemeManager.sideBtn());
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnMouseEntered(e -> b.setStyle(ThemeManager.sideBtnHoverAdmin()));
        b.setOnMouseExited(e  -> b.setStyle(ThemeManager.sideBtn()));
        ThemeManager.addListener(() -> b.setStyle(ThemeManager.sideBtn()));
        return b;
    }

    // Team sidebar button , blue hover
    static Button sideBtnTeam(String text) {
        Button b = new Button(text);
        b.setStyle(ThemeManager.sideBtn());
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnMouseEntered(e -> b.setStyle(ThemeManager.sideBtnHoverTeam()));
        b.setOnMouseExited(e  -> b.setStyle(ThemeManager.sideBtn()));
        ThemeManager.addListener(() -> b.setStyle(ThemeManager.sideBtn()));
        return b;
    }

    // Generic sidebar button (used for citizen;keeps original orange hover)
    static Button sideBtn(String text) {
        Button b = new Button(text);
        b.setStyle(ThemeManager.sideBtn());
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnMouseEntered(e -> b.setStyle(ThemeManager.sideBtnHover()));
        b.setOnMouseExited(e  -> b.setStyle(ThemeManager.sideBtn()));
        ThemeManager.addListener(() -> b.setStyle(ThemeManager.sideBtn()));
        return b;
    }

    static Label label(String text, double size, boolean bold, Color c) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(c);
        ThemeManager.addListener(() -> l.setTextFill(c));
        return l;
    }

    static Label dynLabel(String text, double size, boolean bold, Supplier<Color> colorFn) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(colorFn.get());
        ThemeManager.addListener(() -> l.setTextFill(colorFn.get()));
        return l;
    }

    static TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle(ThemeManager.fieldStyle());
        f.setMaxWidth(400);
        ThemeManager.addListener(() -> f.setStyle(ThemeManager.fieldStyle()));
        return f;
    }

    static PasswordField passField() {
        PasswordField f = new PasswordField();
        f.setStyle(ThemeManager.fieldStyle());
        f.setMaxWidth(400);
        ThemeManager.addListener(() -> f.setStyle(ThemeManager.fieldStyle()));
        return f;
    }

    static TextArea textArea(String prompt, boolean editable) {
        TextArea a = new TextArea();
        a.setPromptText(prompt);
        a.setEditable(editable);
        a.setWrapText(true);
        a.setStyle(ThemeManager.fieldStyle());
        ThemeManager.addListener(() -> a.setStyle(ThemeManager.fieldStyle()));
        return a;
    }

    static <T> ComboBox<T> combo() {
        ComboBox<T> c = new ComboBox<>();
        c.setStyle(ThemeManager.fieldStyle());
        c.setMaxWidth(400);
        ThemeManager.addListener(() -> c.setStyle(ThemeManager.fieldStyle()));
        return c;
    }

    static VBox card(Node... children) {
        VBox v = new VBox(10);
        v.setStyle(ThemeManager.cardStyle());
        v.setPadding(new Insets(14, 18, 14, 18));
        v.getChildren().addAll(children);
        ThemeManager.addListener(() -> v.setStyle(ThemeManager.cardStyle()));
        return v;
    }

    static VBox formRow(String labelText, Node input) {
        Label l = label(labelText, 12, false, ThemeManager.textSec());
        ThemeManager.addListener(() -> l.setTextFill(ThemeManager.textSec()));
        VBox v = new VBox(4, l, input);
        v.setFillWidth(true);
        return v;
    }

    static Region hSpacer() { Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r; }
    static Region vSpacer() { Region r = new Region(); VBox.setVgrow(r, Priority.ALWAYS); return r; }

    static Separator sep() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color:" + ThemeManager.toHex(ThemeManager.border()) + ";");
        return s;
    }

    static void fadeIn(Node n) {
        FadeTransition ft = new FadeTransition(Duration.millis(300), n);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    static void applyRootStyle(Region r) {
        r.setStyle(ThemeManager.rootStyle());
        ThemeManager.addListener(() -> r.setStyle(ThemeManager.rootStyle()));
    }

    static void applyPanelStyle(Region r) {
        r.setStyle(ThemeManager.panelStyle());
        ThemeManager.addListener(() -> r.setStyle(ThemeManager.panelStyle()));
    }

    static void applyCardStyle(Region r) {
        r.setStyle(ThemeManager.cardStyle());
        ThemeManager.addListener(() -> r.setStyle(ThemeManager.cardStyle()));
    }

    

    static void info(Stage owner, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.setTitle("Information");
        styleAlertImproved(a);
        if (owner != null) a.initOwner(owner);
        a.showAndWait();
    }

    static void error(Stage owner, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.setTitle("Error");
        styleAlertImproved(a);
        if (owner != null) a.initOwner(owner);
        a.showAndWait();
    }

    static boolean confirm(Stage owner, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.setTitle("Confirm");
        styleAlertImproved(a);
        if (owner != null) a.initOwner(owner);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.YES;
    }

    
    private static void styleAlertImproved(Alert a) {
        DialogPane dp = a.getDialogPane();
        
        
        Color bgColor = ThemeManager.isDark() ? Color.web("#1A2642") : Color.web("#f8f8f8");
        Color textColor = ThemeManager.isDark() ? Color.web("#f0f5ff") : Color.web("#0d111e");
        Color headerColor = ThemeManager.isDark() ? Color.web("#e3f2fd") : Color.web("#1e40af");
        Color buttonBg = ThemeManager.isDark() ? Color.web("#2563eb") : Color.web("#2563eb");
        
        
        dp.setStyle(
            "-fx-background-color:" + ThemeManager.toHex(bgColor) + ";" +
            "-fx-padding: 20px;" +
            "-fx-font-family: 'Segoe UI';"
        );
        
        
        dp.setContentText(a.getContentText());
        

        dp.lookupAll(".label").forEach(node -> {
            if (node instanceof Label) {
                Label lbl = (Label) node;
                lbl.setTextFill(textColor);
                lbl.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
                lbl.setWrapText(true);
                lbl.setStyle(
                    "-fx-text-fill:" + ThemeManager.toHex(textColor) + ";" +
                    "-fx-font-family: 'Segoe UI';" +
                    "-fx-font-size: 14px;" +
                    "-fx-padding: 8px;"
                );
            }
        });
        
        
        dp.lookupAll(".header-panel").forEach(node -> {
            node.setStyle("-fx-background-color: transparent;");
        });
        
    
        dp.lookupAll(".button-bar").forEach(node -> {
            node.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-padding: 16px 0 0 0;"
            );
        });
        
        
        dp.lookupAll(".button").forEach(node -> {
            if (node instanceof Button) {
                Button btn = (Button) node;
                String btnText = btn.getText();
                
                
                Color btnColor = buttonBg;
                if (btnText != null && (btnText.contains("No") || btnText.contains("Cancel"))) {
                    btnColor = Color.web("#6b7280");
                } else if (btnText != null && (btnText.contains("OK") || btnText.contains("Yes"))) {
                    btnColor = Color.web("#16a34a");
                }
                
                applyButtonStyle(btn, btnColor, textColor);
            }
        });
        
        // Add theme change listener
        Runnable updateAlert = () -> {
            Color newBg = ThemeManager.isDark() ? Color.web("#1A2642") : Color.web("#f8f8f8");
            Color newText = ThemeManager.isDark() ? Color.web("#f0f5ff") : Color.web("#0d111e");
            Color newButtonBg = ThemeManager.isDark() ? Color.web("#2563eb") : Color.web("#2563eb");
            
            dp.setStyle(
                "-fx-background-color:" + ThemeManager.toHex(newBg) + ";" +
                "-fx-padding: 20px;" +
                "-fx-font-family: 'Segoe UI';"
            );
            
            dp.lookupAll(".label").forEach(node -> {
                if (node instanceof Label) {
                    Label lbl = (Label) node;
                    lbl.setTextFill(newText);
                    lbl.setStyle(
                        "-fx-text-fill:" + ThemeManager.toHex(newText) + ";" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 8px;"
                    );
                }
            });
            
            dp.lookupAll(".button").forEach(node -> {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    applyButtonStyle(btn, newButtonBg, newText);
                }
            });
        };
        
        ThemeManager.addListener(updateAlert);
    }

    private static void applyButtonStyle(Button btn, Color bgColor, Color textColor) {
        btn.setStyle(
            "-fx-background-color:" + ThemeManager.toHex(bgColor) + ";" +
            "-fx-text-fill:" + ThemeManager.toHex(Color.web("#ffffff")) + ";" +
            "-fx-padding: 10px 24px;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;" +
            "-fx-border-radius: 6;"
        );
        
        btn.setOnMouseEntered(e ->
            btn.setStyle(
                "-fx-background-color:" + ThemeManager.toHex(bgColor.brighter()) + ";" +
                "-fx-text-fill: white;" +
                "-fx-padding: 10px 24px;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0.3, 0, 2);"
            )
        );
        
        btn.setOnMouseExited(e ->
            btn.setStyle(
                "-fx-background-color:" + ThemeManager.toHex(bgColor) + ";" +
                "-fx-text-fill: white;" +
                "-fx-padding: 10px 24px;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
            )
        );
    }

    
    //logo 


    static Node logoWidget(double height) {
        
        javafx.scene.image.Image img = null;
        String[] paths = {
            "file:sda.png",
            "file:src/sda.png",
            "file:resources/sda.png",
            "file:assets/sda.png"
        };
        for (String p : paths) {
            try {
                javafx.scene.image.Image candidate = new javafx.scene.image.Image(p, false);
                if (!candidate.isError()) { img = candidate; break; }
            } catch (Exception ignored) {}
        }

        if (img != null && !img.isError()) {
        
            javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(img);
            iv.setFitHeight(height);
            iv.setFitWidth(height);
            iv.setPreserveRatio(true);
            iv.setSmooth(true);

            Circle clip = new Circle(height / 2, height / 2, height / 2);
            iv.setClip(clip);

            Circle glow = new Circle(height / 2);
            glow.setFill(Color.web("#0e2240"));
            glow.setStroke(Color.web("#14b8a6"));
            glow.setStrokeWidth(1.5);
            glow.setEffect(new javafx.scene.effect.DropShadow(height * 0.6, Color.web("#14b8a688")));

            StackPane imgStack = new StackPane(glow, iv);
            imgStack.setPrefSize(height, height);
            imgStack.setMaxSize(height, height);

            Label brand = new Label("INCERIA");
            brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, Math.max(9, height * 0.32)));
            brand.setTextFill(Color.web("#14b8a6"));
            brand.setStyle("-fx-letter-spacing:3;");

            VBox box = new VBox(2, imgStack, brand);
            box.setAlignment(Pos.CENTER);
            return box;
        } else {

            double sz = height;
            Canvas c = new Canvas(sz, sz + height * 0.38);
            GraphicsContext g = c.getGraphicsContext2D();

            RadialGradient radGlow = new RadialGradient(0, 0, sz/2, sz/2, sz/2,
                false, CycleMethod.NO_CYCLE,
                new Stop(0.5, Color.web("#14b8a622")),
                new Stop(1.0, Color.TRANSPARENT));
            g.setFill(radGlow);
            g.fillOval(0, 0, sz, sz);

            g.setFill(Color.web("#0e2240"));
            g.fillOval(sz*0.05, sz*0.05, sz*0.90, sz*0.90);

            g.setStroke(Color.web("#14b8a6"));
            g.setLineWidth(sz * 0.04);
            g.strokeOval(sz*0.08, sz*0.08, sz*0.84, sz*0.84);

            double cx = sz/2, cy = sz/2 - sz*0.04;
            double pinH = sz * 0.38, pinW = sz * 0.22;
    
            g.setFill(Color.web("#14b8a6"));
            g.fillOval(cx - pinW/2, cy - pinH*0.45, pinW, pinH*0.6);
      
            g.beginPath();
            g.moveTo(cx - pinW/2, cy - pinH*0.15);
            g.lineTo(cx, cy + pinH*0.42);
            g.lineTo(cx + pinW/2, cy - pinH*0.15);
            g.setFill(Color.web("#14b8a6"));
            g.fill();
    
            g.setFill(Color.web("#0e2240"));
            g.fillOval(cx - pinW*0.22, cy - pinH*0.22, pinW*0.44, pinW*0.44);

            g.setFill(Color.web("#14b8a6"));
            g.setFont(Font.font("Segoe UI", FontWeight.BOLD, Math.max(8, sz * 0.22)));
            double tw = "INCERIA".length() * sz * 0.13;
            g.fillText("INCERIA", cx - tw / 2, sz + sz * 0.3);

            return c;
        }
    }

    static Color statusColor(IncidentStatus s) {
        if (s == null) return ThemeManager.textMuted();
        switch (s) {
            case REPORTED:      return Color.web("#dc2626");
            case PENDING:       return Color.web("#787878");
            case TEAM_ASSIGNED: return Color.web("#dcc814");
            case IN_PROGRESS:   return Color.web("#ea7c14");
            case UNDER_REVIEW:  return Color.web("#8c1edc");
            case RESOLVED:      return Color.web("#22c55e");
            default:            return ThemeManager.textMuted();
        }
    }
}


//map

class MapCanvas extends Canvas implements SystemObserver {
    private static final double NODE_R = 22;
    private static final String[] NAMES = {"City Center","Green Valley","Western Bridge","Seon's Alley"};
    private final SystemFacade facade;

    public MapCanvas(SystemFacade facade, double w, double h) {
        super(w, h);
        this.facade = facade;
        facade.addObserver(this);
        ThemeManager.addListener(this::draw);
        draw();
    }

    public void draw() {
        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth(), h = getHeight();
        g.clearRect(0, 0, w, h);

        // Background
        g.setFill(ThemeManager.isDark() ? Color.web("#0a0e1a") : Color.web("#e8edf8"));
        g.fillRect(0, 0, w, h);

        // Grid
        g.setStroke(ThemeManager.isDark() ? Color.web("#16203480") : Color.web("#c0c8e080"));
        g.setLineWidth(1);
        for (double x = 0; x < w; x += 38) { g.beginPath(); g.moveTo(x,0); g.lineTo(x,h); g.stroke(); }
        for (double y = 0; y < h; y += 38) { g.beginPath(); g.moveTo(0,y); g.lineTo(w,y); g.stroke(); }

        // Title
        g.setFill(ThemeManager.accentTeal());
        g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        g.fillText("LIVE INCIDENT MAP", 14, 20);

        List<MapPoint> pts = new ArrayList<>(facade.getAllMapPoints());
        double[] px = new double[pts.size()], py = new double[pts.size()];
        for (int i = 0; i < pts.size(); i++) {
            px[i] = clamp(pts.get(i).getRX() * w, NODE_R + 5, w - NODE_R - 5);
            py[i] = clamp(pts.get(i).getRY() * h, NODE_R + 5, h - NODE_R - 5);
        }

        drawRoads(g, pts, px, py);

        // Nodes
        for (int i = 0; i < pts.size(); i++) {
            MapPoint pt = pts.get(i);
            Color nc = awtToFx(pt.getColor());
            RadialGradient glow = new RadialGradient(0, 0, px[i], py[i], NODE_R + 12,
                false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.color(nc.getRed(), nc.getGreen(), nc.getBlue(), 0.25)),
                new Stop(1, Color.TRANSPARENT));
            g.setFill(glow);
            g.fillOval(px[i]-NODE_R-12, py[i]-NODE_R-12, (NODE_R+12)*2, (NODE_R+12)*2);

            g.setFill(Color.color(nc.getRed()*0.6, nc.getGreen()*0.6, nc.getBlue()*0.6, 1.0));
            g.fillOval(px[i]-NODE_R, py[i]-NODE_R, NODE_R*2, NODE_R*2);
            g.setStroke(nc); g.setLineWidth(2.5);
            g.strokeOval(px[i]-NODE_R, py[i]-NODE_R, NODE_R*2, NODE_R*2);

            g.setFill(Color.WHITE); g.fillOval(px[i]-4, py[i]-4, 9, 9);

            String name = i < NAMES.length ? NAMES[i] : pt.getLocation().name();
            g.setFill(ThemeManager.textPrim());
            g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            double tw = computeTextWidth(name, 11);
            g.fillText(name, px[i]-tw/2, py[i]+NODE_R+15);

            String badge = badge(pt.getCurrentStatus());
            g.setFill(nc);
            g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
            double bw = computeTextWidth(badge, 10);
            g.fillText(badge, px[i]-bw/2, py[i]+NODE_R+28);
        }
       
    }

    private void drawRoads(GraphicsContext g, List<MapPoint> pts, double[] px, double[] py) {
        Color defaultRoad = ThemeManager.isDark() ? Color.web("#28416e80") : Color.web("#8090b080");
        g.setLineDashes(6, 5);
        g.setLineWidth(2);
        g.setStroke(defaultRoad);

        for (int i = 0; i < pts.size(); i++)
            for (int j = i + 1; j < pts.size(); j++) {
                g.beginPath(); g.moveTo(px[i],py[i]); g.lineTo(px[j],py[j]); g.stroke();
            }
        g.setLineDashes(null);

        boolean colored = false;
        for (int i = 0; i < pts.size() && !colored; i++) {
            MapPoint pt = pts.get(i);
            if (pt.getCurrentStatus() != IncidentStatus.RESOLVED && i + 1 < pts.size()) {
                Color nc = awtToFx(pt.getColor());
                g.setLineWidth(4);
                g.setStroke(nc);
                g.setLineDashes(null);
                g.beginPath(); g.moveTo(px[i], py[i]); g.lineTo(px[i+1], py[i+1]); g.stroke();
                colored = true;
            }
        }
        g.setLineDashes(null);
        g.setLineWidth(1);
    }

    private Color awtToFx(java.awt.Color c) {
        return Color.rgb(c.getRed(), c.getGreen(), c.getBlue());
    }
    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
    private double computeTextWidth(String s, double size) { return s.length() * size * 0.58; }
    private String badge(IncidentStatus s) {
        if (s == null || s == IncidentStatus.RESOLVED) return "SAFE";
        switch (s) {
            case REPORTED:      return "DANGER";
            case PENDING:       return "PENDING";
            case TEAM_ASSIGNED: return "ASSIGNED";
            case IN_PROGRESS:   return "ACTIVE";
            case UNDER_REVIEW:  return "REVIEW";
            default:            return "SAFE";
        }
    }

    @Override public void onIncidentUpdated(Incident i)    { Platform.runLater(this::draw); }
    @Override public void onMapUpdated(MapLocation l, IncidentStatus s) { Platform.runLater(this::draw); }
    @Override public void onDisputeRaised(Incident i)      { Platform.runLater(this::draw); }
}



class LegendPanel {
    static VBox build() {
        VBox leg = new VBox(6);
        leg.setStyle(ThemeManager.cardStyle());
        leg.setPadding(new Insets(10, 12, 10, 12));
        ThemeManager.addListener(() -> leg.setStyle(ThemeManager.cardStyle()));

        Label title = new Label("MAP STATUS");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        title.setTextFill(ThemeManager.textMuted());
        ThemeManager.addListener(() -> title.setTextFill(ThemeManager.textMuted()));
        leg.getChildren().add(title);

        String[][] legend = {
            {"#dc1e1e","Reported"},
            {"#787878","Pending"},
            {"#dcc814","Assigned"},
            {"#e68c14","In Progress"},
            {"#8c1edc","Under Review"},
            {"#22c55e","Resolved"}
        };
        for (String[] l : legend) {
            HBox row = new HBox(6);
            row.setAlignment(Pos.CENTER_LEFT);
            Circle dot = new Circle(5, Color.web(l[0]));
            Label lbl = new Label(l[1]);
            lbl.setFont(Font.font("Segoe UI", 11));
            lbl.setTextFill(Color.web(l[0]));
            row.getChildren().addAll(dot, lbl);
            leg.getChildren().add(row);
        }
        return leg;
    }
}


class TopBar extends HBox {
    private final Button themeToggle;

    public TopBar(String title, String info, Runnable onLogout) {
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(10, 20, 10, 20));
        setSpacing(16);
        FX.applyPanelStyle(this);
        setStyle(getStyle() + "-fx-border-color:" + ThemeManager.toHex(ThemeManager.border()) +
                 ";-fx-border-width:0 0 1 0;");
        ThemeManager.addListener(() -> setStyle(ThemeManager.panelStyle() +
            "-fx-border-color:" + ThemeManager.toHex(ThemeManager.border()) + ";-fx-border-width:0 0 1 0;"));

        Label titleLbl = FX.dynLabel(title, 15, true, ThemeManager::textPrim);
        Label infoLbl  = FX.dynLabel(info,  12, false, ThemeManager::textPrim);

        themeToggle = FX.btn(
            ThemeManager.isDark() ? "☀ Light" : "☾ Dark",
            ThemeManager.isDark()
                ? Color.web("#4a148c")
                : Color.web("#ffffff")
        );
        themeToggle.setMinWidth(90);
        themeToggle.setOnAction(e -> {
            ThemeManager.toggle();
            themeToggle.setText(ThemeManager.isDark() ? "☀ Light" : "☾ Dark");
        });

        Button logout = FX.btn("Logout", Color.web("#d32f2f"));

        Runnable updateLogout = () -> {
            logout.setStyle(
                "-fx-background-color: " + (ThemeManager.isDark() ? "#ffffff" : "#d32f2f") + ";" +
                "-fx-text-fill: " + (ThemeManager.isDark() ? "#000000" : "#ffffff") + ";" +
                "-fx-background-radius: 6;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
            );
        };

        updateLogout.run();
        ThemeManager.addListener(updateLogout);
    
        logout.setMinWidth(80);
        logout.setOnAction(e -> onLogout.run());

        Node logo = FX.logoWidget(36);
        getChildren().addAll(logo, titleLbl, FX.hSpacer(), infoLbl, FX.hSpacer(), themeToggle, logout);
    }
}


class RoleSelectionScreen extends Stage {
    private final SystemFacade facade = SystemFacade.getInstance();

    public RoleSelectionScreen() {
        setTitle("Emergency Response System");
        setMinWidth(700);
        setMinHeight(550);
        setWidth(950);
        setHeight(680);
        initStyle(StageStyle.DECORATED);
        buildUI();
    }

    private void buildUI() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background-color:transparent; -fx-background:transparent;");

        VBox root = new VBox(0);
        root.setFillWidth(true);
        applyRootBg(root);
        ThemeManager.addListener(() -> applyRootBg(root));

        Button themeBtn = new Button();
        themeBtn.setText(ThemeManager.isDark() ? "☀  Light Mode" : "☾  Dark Mode");
        styleThemeBtn(themeBtn);
        themeBtn.setOnAction(e -> {
            ThemeManager.toggle();
            themeBtn.setText(ThemeManager.isDark() ? "☀  Light Mode" : "☾  Dark Mode");
            styleThemeBtn(themeBtn);
        });
        ThemeManager.addListener(() -> styleThemeBtn(themeBtn));

        Node logoTopLeft = FX.logoWidget(44);

        HBox topBar = new HBox(12, logoTopLeft, FX.hSpacer(), themeBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 24, 0, 20));
        topBar.setStyle("-fx-background-color:transparent;");

        Label title = new Label("EMERGENCY DISPATCH SYSTEM");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 34));
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);
        applyTitleColor(title);
        ThemeManager.addListener(() -> applyTitleColor(title));

        String dbStatus = facade.isDbConnected() ? "● DB: Connected" : "● DB: Offline (in-memory)";
        Color  dbColor  = facade.isDbConnected() ? ThemeManager.success() : ThemeManager.accentOrange();
        Label  dbLbl    = new Label(dbStatus);
        dbLbl.setFont(Font.font("Segoe UI", 12));
        dbLbl.setTextFill(dbColor);
        dbLbl.setAlignment(Pos.CENTER);
        dbLbl.setMaxWidth(Double.MAX_VALUE);

        Label sub = new Label("Select Your Role To Continue");
        sub.setFont(Font.font("Segoe UI", 20));
        sub.setAlignment(Pos.CENTER);
        sub.setMaxWidth(Double.MAX_VALUE);
        applySubColor(sub);
        ThemeManager.addListener(() -> applySubColor(sub));

        VBox titleBlock = new VBox(8, title, dbLbl);
        titleBlock.setAlignment(Pos.CENTER);
        titleBlock.setPadding(new Insets(24, 0, 10, 0));

        VBox subBlock = new VBox(sub);
        subBlock.setAlignment(Pos.CENTER);
        subBlock.setPadding(new Insets(18, 0, 24, 0));

        VBox citizenCard = roleCard(
            "Citizen",
            Color.web("#cd69fd"),
            new String[]{"Report Incident", "Track Status", "Raise  Dispute"},
            e -> openCitizenReg()
        );
        VBox adminCard = roleCard(
            "Admin",
            ThemeManager.accentOrange(),
            new String[]{"View all Incident", "Manage teams", "Resolve Disputes"},
            e -> openAdminLogin()
        );
        VBox teamCard = roleCard(
            "Team",
            ThemeManager.accentBlue(),
            new String[]{"View assigned jobs", "Update status", "Mark Resolved"},
            e -> openTeamLogin()
        );

        HBox cardsRow = new HBox(24, citizenCard, adminCard, teamCard);
        cardsRow.setAlignment(Pos.CENTER);
        cardsRow.setPadding(new Insets(0, 40, 32, 40));
        cardsRow.setFillHeight(false);
        cardsRow.setStyle("-fx-background-color:transparent;");

        HBox.setHgrow(citizenCard, Priority.ALWAYS);
        HBox.setHgrow(adminCard,   Priority.ALWAYS);
        HBox.setHgrow(teamCard,    Priority.ALWAYS);

        Label footer = new Label("Emergency Services 24/7 - Protecting Communities");
        footer.setFont(Font.font("Segoe UI", 12));
        footer.setMaxWidth(Double.MAX_VALUE);
        footer.setAlignment(Pos.CENTER);
        applyFooterColor(footer);
        ThemeManager.addListener(() -> applyFooterColor(footer));

        HBox footerBox = new HBox(footer);
        footerBox.setAlignment(Pos.CENTER);
        footerBox.setPadding(new Insets(0, 0, 24, 0));
        footerBox.setStyle("-fx-background-color:transparent;");

        root.getChildren().addAll(topBar, titleBlock, subBlock, cardsRow, footerBox);
        FX.fadeIn(root);

        scroll.setContent(root);
        applyScrollBg(scroll);
        ThemeManager.addListener(() -> applyScrollBg(scroll));

        setScene(new Scene(scroll));
    }

    private void applyRootBg(Region r) {
        r.setStyle("-fx-background-color:" + ThemeManager.bgCss() + ";");
    }

    private void applyScrollBg(ScrollPane sp) {
        sp.setStyle("-fx-background-color:" + ThemeManager.bgCss() +
                    "; -fx-background:" + ThemeManager.bgCss() + ";");
    }

    private void applyTitleColor(Label l) {
        l.setTextFill(ThemeManager.textPrim());
    }

    private void applySubColor(Label l) {
        l.setTextFill(ThemeManager.textSec());
    }

    private void applyFooterColor(Label l) {
        l.setTextFill(ThemeManager.textMuted());
    }

    private void styleThemeBtn(Button b) {
        String bg = ThemeManager.isDark() ? "#374151" : "#1f2937";
        b.setStyle(
            "-fx-background-color:" + bg + ";" +
            "-fx-text-fill:#ffffff;" +
            "-fx-background-radius:20;" +
            "-fx-padding:7 18;" +
            "-fx-font-size:13;" +
            "-fx-cursor:hand;"
        );
    }

    private VBox roleCard(String role, Color accent, String[] bullets,
                          javafx.event.EventHandler<?> action) {

        VBox card = new VBox(0);
        card.setAlignment(Pos.TOP_LEFT);
        card.setPadding(new Insets(28, 24, 24, 24));
        card.setPrefWidth(260);
        card.setMaxWidth(320);
        card.setMinWidth(200);
        card.setPrefHeight(310);
        card.setMinHeight(260);
        card.setMaxHeight(360);

        applyCardStyle(card, accent);
        ThemeManager.addListener(() -> applyCardStyle(card, accent));

        Label roleLabel = new Label(role);
        roleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        roleLabel.setTextFill(accent);
        roleLabel.setPadding(new Insets(0, 0, 16, 0));

        VBox bulletsBox = new VBox(12);
        bulletsBox.setPadding(new Insets(0, 0, 20, 0));
        for (String b : bullets) {
            Label dot  = new Label("•");
            dot.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
            dot.setTextFill(ThemeManager.textPrim());
            ThemeManager.addListener(() -> dot.setTextFill(ThemeManager.textPrim()));

            Label text = new Label(b);
            text.setFont(Font.font("Segoe UI", 15));
            text.setTextFill(ThemeManager.textPrim());
            text.setWrapText(true);
            ThemeManager.addListener(() -> text.setTextFill(ThemeManager.textPrim()));

            HBox row = new HBox(10, dot, text);
            row.setAlignment(Pos.CENTER_LEFT);
            bulletsBox.getChildren().add(row);
        }

        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button enterBtn = new Button("Enter");
        enterBtn.setMaxWidth(Double.MAX_VALUE);
        enterBtn.setFont(Font.font("Segoe UI", 15));
        applyEnterBtn(enterBtn, accent);
        enterBtn.setOnMouseEntered(e -> applyEnterBtnHover(enterBtn, accent));
        enterBtn.setOnMouseExited(e  -> applyEnterBtn(enterBtn, accent));
        ThemeManager.addListener(() -> applyEnterBtn(enterBtn, accent));
        FX.addClickAnim(enterBtn);

        @SuppressWarnings("unchecked")
        javafx.event.EventHandler<javafx.event.ActionEvent> typedAction =
            (javafx.event.EventHandler<javafx.event.ActionEvent>) action;
        enterBtn.setOnAction(typedAction);

        card.getChildren().addAll(roleLabel, bulletsBox, spacer, enterBtn);
        FX.fadeIn(card);
        return card;
    }

    private void applyCardStyle(VBox card, Color accent) {
        card.setStyle(
            "-fx-background-color:" + ThemeManager.toHex(ThemeManager.card()) + ";" +
            "-fx-border-color:" + ThemeManager.toHex(accent) + ";" +
            "-fx-border-radius:14;" +
            "-fx-background-radius:14;" +
            "-fx-border-width:1.5;"
        );
    }

    private void applyEnterBtn(Button b, Color accent) {
        b.setStyle(
            "-fx-background-color:" + ThemeManager.toHex(accent) + ";" +
            "-fx-text-fill:#ffffff;" +
            "-fx-background-radius:22;" +
            "-fx-font-size:15;" +
            "-fx-padding:9 0;" +
            "-fx-cursor:hand;"
        );
    }

    private void applyEnterBtnHover(Button b, Color accent) {
        b.setStyle(
            "-fx-background-color:" + ThemeManager.toHex(accent.brighter()) + ";" +
            "-fx-text-fill:#ffffff;" +
            "-fx-background-radius:22;" +
            "-fx-font-size:15;" +
            "-fx-padding:9 0;" +
            "-fx-cursor:hand;"
        );
    }

    private void openCitizenReg()  { new CitizenNameEmailScreen(this).show(); }
    private void openAdminLogin()  { new AdminLoginScreen(this).show(); }
    private void openTeamLogin()   { new TeamLoginScreen(this).show(); }
}

// CITIZEN REGISTRATION

class CitizenNameEmailScreen extends Stage {
    private final Stage parent;
    private TextField nameF, emailF;

    public CitizenNameEmailScreen(Stage parent) {
        this.parent = parent;
        setTitle("Citizen Registration");
        setWidth(500);
        setHeight(480);
        setResizable(true);
        initStyle(StageStyle.DECORATED);
        initOwner(parent);
        buildUI();
    }
    public Stage getParentStage() {
        return parent;
    }

    private void buildUI() {
        VBox root = new VBox(0);
        FX.applyRootStyle(root);
        root.setPadding(new Insets(28, 48, 28, 48));

        Button back = new Button("← Back");
        String backBase =
            "-fx-background-color: transparent;" +
            "-fx-border-color: #9c27b0;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: #9c27b0;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 5 14 5 14;" +
            "-fx-cursor: hand;";
        String backHover =
            "-fx-background-color: #9c27b0;" +
            "-fx-border-color: #9c27b0;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 5 14 5 14;" +
            "-fx-cursor: hand;";
        back.setStyle(backBase);
        back.setOnMouseEntered(e -> back.setStyle(backHover));
        back.setOnMouseExited(e -> back.setStyle(backBase));
        back.setOnAction(e -> close());

        Label title = FX.dynLabel("Citizen Registration", 22, true, ThemeManager::textPrim);
        Label sub = FX.dynLabel("Enter your details to continue", 12, false, ThemeManager::textSec);

        nameF = FX.field("e.g. Ali Hassan");
        emailF = FX.field("e.g. ali@email.com");
        nameF.setMaxWidth(Double.MAX_VALUE);
        emailF.setMaxWidth(Double.MAX_VALUE);

        Button cont = new Button("Continue →");
        cont.setMaxWidth(Double.MAX_VALUE);
        cont.setPrefHeight(44);
        String contBase =
            "-fx-background-color: linear-gradient(to right, #d1c4e9, #f3e5f5);" +
            "-fx-background-radius: 10;" +
            "-fx-text-fill: #4a148c;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(186,104,200,0.4), 10, 0.3, 0, 2);";

        String contHover =
            "-fx-background-color: linear-gradient(to right, #f3e5f5, #d1c4e9);" +
            "-fx-background-radius: 10;" +
            "-fx-text-fill: #4a148c;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(186,104,200,0.6), 14, 0.4, 0, 3);";
        cont.setStyle(contBase);
        cont.setOnMouseEntered(e -> cont.setStyle(contHover));
        cont.setOnMouseExited(e -> cont.setStyle(contBase));
        cont.setOnAction(e -> proceed());

        HBox backBox = new HBox(back);
        backBox.setAlignment(Pos.CENTER_RIGHT);

        
        Node logoCorner = FX.logoWidget(38);
        HBox logoBar = new HBox(logoCorner);
        logoBar.setAlignment(Pos.CENTER_LEFT);
        logoBar.setPadding(new Insets(12, 0, 0, 0));
        logoBar.setStyle("-fx-background-color:transparent;");

        VBox form = new VBox(16, logoBar, title, sub,
            new VBox(4, FX.dynLabel("Full Name", 12, false, ThemeManager::textSec), nameF),
            new VBox(4, FX.dynLabel("Email Address", 12, false, ThemeManager::textSec), emailF),
            cont,
            backBox
            
        );
        form.setFillWidth(true);
        form.setMaxWidth(420);

        StackPane centerPane = new StackPane(form);
        centerPane.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(centerPane, Priority.ALWAYS);
        root.getChildren().add(centerPane);

        FX.fadeIn(root);
        setScene(new Scene(root));
    }

    private void proceed() {
        ValidationResult nr = SystemFacade.getInstance().validateName(nameF.getText());
        if (!nr.isValid()) { FX.error(this, nr.getMessage()); return; }
        ValidationResult er = SystemFacade.getInstance().validateEmail(emailF.getText());
        if (!er.isValid()) { FX.error(this, er.getMessage()); return; }

        String email = emailF.getText().trim().toLowerCase();
        if (SystemFacade.getInstance().hasDeclarationAccepted(email)) {
            try {
                Citizen citizen = SystemFacade.getInstance().registerCitizen(nameF.getText(), email, true);
                if (SystemFacade.getInstance().isCitizenBlocked(citizen.getEmail())) {
                    FX.error(this, "⚠ Your account has been temporarily blocked.\nPlease contact emergency services.");
                    return;
                }
                new CitizenDashboard(citizen).show();
                parent.close();
                close();
            } catch (Exception ex) { FX.error(this, ex.getMessage()); }
        } else {
            new LegalDeclarationScreen(this, nameF.getText().trim(), email).show();
        }
    }
}
  


// LEGAL DECLARATION 

class LegalDeclarationScreen extends Stage {
    private final Stage parent;
    private final String name, email;

    public LegalDeclarationScreen(Stage parent, String name, String email) {
        this.parent = parent;
        this.name = name;
        this.email = email;

        setTitle("Legal Declaration");
        setWidth(560);
        setHeight(520);
        initStyle(StageStyle.DECORATED);
        initOwner(parent);

        buildUI();
    }

    private void buildUI() {
        VBox root = new VBox(14);
        FX.applyRootStyle(root);
        root.setPadding(new Insets(28, 38, 28, 38));

        Node legalLogo = FX.logoWidget(36);
        HBox legalLogoBar = new HBox(legalLogo);
        legalLogoBar.setAlignment(Pos.CENTER_LEFT);
        legalLogoBar.setStyle("-fx-background-color:transparent;");

        Label title = FX.dynLabel("Legal Declaration", 22, true, ThemeManager::textPrim);

        TextArea text = FX.textArea("", false);
        text.setText(
            "TERMS OF USE — EMERGENCY REPORTING SYSTEM\n\n" +
            "By accessing this system, you agree:\n\n" +
            "1. All incident reports must be truthful and accurate.\n" +
            "   Filing false reports is a criminal offense.\n\n" +
            "2. This platform is for genuine emergencies only.\n\n" +
            "3. Your personal data is stored securely for incident\n" +
            "   management purposes only.\n\n" +
            "4. Emergency response times may vary based on resources.\n\n" +
            "5. Disputes must be filed in good faith.\n\n" +
            "Thank you for helping keep our community safe."
        );

        text.setStyle(
            "-fx-font-family: 'Segoe UI';" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #4a148c;" +
            "-fx-control-inner-background: #f3e5f5;" +
            "-fx-highlight-fill: #ce93d8;" +
            "-fx-highlight-text-fill: white;"
        );

        VBox.setVgrow(text, Priority.ALWAYS);

        CheckBox accept = new CheckBox("I have read and accept the Legal Declaration");
        Runnable updateStyle = () -> {
            accept.setStyle(
                "-fx-text-fill: " + ThemeManager.toHex(ThemeManager.textPrim()) + ";" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-font-size: 13px;"
            );
        };
        updateStyle.run();
        ThemeManager.addListener(updateStyle);

        Button proceed = FX.btn("Proceed to Dashboard", ThemeManager.success());

        String baseStyle =
            "-fx-background-color: linear-gradient(to right, #b39ddb, #7e57c2);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(126,87,194,0.5), 10, 0.3, 0, 3);";

        String hoverStyle =
            "-fx-background-color: linear-gradient(to right, #7e57c2, #b39ddb);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(126,87,194,0.8), 16, 0.4, 0, 5);";

        proceed.setStyle(baseStyle);
        proceed.setOnMouseEntered(e -> proceed.setStyle(hoverStyle));
        proceed.setOnMouseExited(e -> proceed.setStyle(baseStyle));
        proceed.setMaxWidth(Double.MAX_VALUE);

        proceed.setOnAction(e -> {
            if (!accept.isSelected()) {
                FX.error(this, "You must accept the Legal Declaration.");
                return;
            }
            try {
                Citizen citizen = SystemFacade.getInstance()
                        .registerCitizen(name, email, true);

                SystemFacade.getInstance()
                        .persistDeclarationAcceptance(email);

                if (SystemFacade.getInstance().isCitizenBlocked(citizen.getEmail())) {
                    FX.error(this, "⚠ Your account has been temporarily blocked.");
                    return;
                }
                new CitizenDashboard(citizen).show();
                if (parent instanceof CitizenNameEmailScreen) {
                    Stage grandParent = ((CitizenNameEmailScreen) parent).getParentStage();
                    grandParent.close();
                }
                parent.close();
                close();

            } catch (Exception ex) {
                FX.error(this, ex.getMessage());
            }
        });

        root.getChildren().addAll(legalLogoBar, title, text, accept, proceed);
        FX.fadeIn(root);
        setScene(new Scene(root));
    }
}

class CitizenDashboard extends Stage implements SystemObserver {
    private final Citizen citizen;
    private final SystemFacade facade = SystemFacade.getInstance();
    private TableView<Incident> table;
    private Label statusBar;

    public CitizenDashboard(Citizen citizen) {
        this.citizen = citizen;
        facade.addObserver(this);
        setTitle("Citizen Dashboard — " + citizen.getName());
        setWidth(1150); setHeight(800);
        initStyle(StageStyle.DECORATED);
        setOnHidden(e -> facade.removeObserver(this));
        buildUI();
        refresh();
    }

    private void buildUI() {
        BorderPane root = new BorderPane();
        FX.applyRootStyle(root);

        root.setTop(new TopBar("Emergency Dispatch — Citizen Portal",
            citizen.getName() + "  |  " + citizen.getEmail(),
            () -> { facade.removeObserver(this); new RoleSelectionScreen().show(); close(); }));

        root.setLeft(buildSidebar());
        root.setCenter(buildCenter());

        statusBar = FX.dynLabel(" Ready", 11, false, ThemeManager::textMuted);
        HBox sb = new HBox(statusBar); FX.applyPanelStyle(sb);
        sb.setPadding(new Insets(4, 12, 4, 12));
        sb.setStyle(sb.getStyle() + "-fx-border-color:" + ThemeManager.toHex(ThemeManager.border()) + ";-fx-border-width:1 0 0 0;");
        root.setBottom(sb);
        FX.fadeIn(root);
        setScene(new Scene(root));
    }

    private VBox buildSidebar() {
        VBox side = new VBox(8);
        FX.applyPanelStyle(side);
        side.setPadding(new Insets(20, 12, 20, 12));
        side.setPrefWidth(200);
        side.setStyle(side.getStyle() + "-fx-border-color:" + ThemeManager.toHex(ThemeManager.border()) + ";-fx-border-width:0 1 0 0;");
        ThemeManager.addListener(() -> side.setStyle(ThemeManager.panelStyle() +
            "-fx-border-color:" + ThemeManager.toHex(ThemeManager.border()) + ";-fx-border-width:0 1 0 0;"));

        side.getChildren().add(FX.dynLabel("ACTIONS", 10, true, ThemeManager::textMuted));

        String[][] actions = {
            {"Report Incident","report"},
            {"View My Incidents","view"},
            {"Track Progress","track"},
            {"Confirm Arrival","confirmArrival"},
            {"Confirm Resolution","confirmResolution"}
        };
        for (String[] a : actions) {
            Button b = FX.sideBtn(a[0]);

            Runnable applyStyle = () -> {
                if (ThemeManager.isDark()) {
                    b.setStyle(
                        "-fx-background-color: transparent;" +
                        "-fx-text-fill: #e3f2fd;" +
                        "-fx-font-size: 12px;"
                    );
                    b.setOnMouseEntered(ev ->
                        b.setStyle(
                            "-fx-background-color: #1e2a44;" +
                            "-fx-text-fill: #ffffff;" +
                            "-fx-background-radius: 6;"
                        )
                    );
                    b.setOnMouseExited(ev ->
                        b.setStyle(
                            "-fx-background-color: transparent;" +
                            "-fx-text-fill: #e3f2fd;"
                        )
                    );
                } else {
                    b.setStyle(
                        "-fx-background-color: transparent;" +
                        "-fx-text-fill: #4a148c;" +
                        "-fx-font-size: 12px;"
                    );
                    b.setOnMouseEntered(ev ->
                        b.setStyle(
                            "-fx-background-color: #b39ddb;" +
                            "-fx-text-fill: #ffffff;" +
                            "-fx-background-radius: 6;"
                        )
                    );
                    b.setOnMouseExited(ev ->
                        b.setStyle(
                            "-fx-background-color: transparent;" +
                            "-fx-text-fill: #4a148c;"
                        )
                    );
                }
            };

            applyStyle.run();
            ThemeManager.addListener(applyStyle);
            String cmd = a[1];
            b.setOnAction(e -> handle(cmd));
            side.getChildren().add(b);
        }

        side.getChildren().add(FX.vSpacer());
        // Legend now in sidebar
        side.getChildren().add(LegendPanel.build());
        return side;
    }

    private SplitPane buildCenter() {
        table = buildTable();
        ScrollPane tScroll = new ScrollPane(table);
        tScroll.setFitToWidth(true); tScroll.setFitToHeight(true);
        FX.applyPanelStyle(tScroll);
        VBox tWrap = new VBox(tScroll);
        tWrap.setPadding(new Insets(14));
        FX.applyRootStyle(tWrap);

        Label tTitle = FX.dynLabel(" My Incidents", 12, false, ThemeManager::textSec);
        FX.applyPanelStyle(new HBox(tTitle));
        tWrap.getChildren().add(0, tTitle);

        MapCanvas map = new MapCanvas(facade, 900, 300);
        StackPane mapWrap = new StackPane(map);
        FX.applyRootStyle(mapWrap);
        mapWrap.setPadding(new Insets(8));
        map.widthProperty().bind(mapWrap.widthProperty().subtract(16));
        map.heightProperty().bind(mapWrap.heightProperty().subtract(16));
        map.widthProperty().addListener((o,a,b) -> map.draw());
        map.heightProperty().addListener((o,a,b) -> map.draw());

        SplitPane sp = new SplitPane(tWrap, mapWrap);
        sp.setOrientation(Orientation.VERTICAL);
        sp.setDividerPositions(0.42);
        sp.setStyle("-fx-background-color:transparent;");
        return sp;
    }

    @SuppressWarnings("unchecked")
    private TableView<Incident> buildTable() {
        TableView<Incident> tv = new TableView<>();
        tv.setStyle(ThemeManager.tableStyle()); tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        ThemeManager.addListener(() -> tv.setStyle(ThemeManager.tableStyle()));

        TableColumn<Incident,String> c1 = new TableColumn<>("Incident ID");   c1.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIncidentId()));
        TableColumn<Incident,String> c2 = new TableColumn<>("Type");          c2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType().name()));
        TableColumn<Incident,String> c3 = new TableColumn<>("Location");      c3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLocation().name()));
        TableColumn<Incident,String> c4 = new TableColumn<>("Status");        c4.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().name()));
        TableColumn<Incident,String> c5 = new TableColumn<>("Reported At");   c5.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFormattedTimestamp()));
        TableColumn<Incident,String> c6 = new TableColumn<>("Team");
        c6.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getAssignedTeam() != null ? d.getValue().getAssignedTeam().getTeamName() : "Pending..."));
        TableColumn<Incident,String> c7 = new TableColumn<>("Reporter #");
        c7.setCellValueFactory(d -> {
            int n = d.getValue().getReporterNumber(citizen.getEmail());
            return new SimpleStringProperty(n > 0 ? "Reporter " + n : "—");
        });

        c4.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                try {
                    Color c = FX.statusColor(IncidentStatus.valueOf(item));
                    setStyle("-fx-text-fill:" + ThemeManager.toHex(c) + ";-fx-font-weight:bold;");
                } catch (Exception e) { setStyle(""); }
            }
        });

        tv.getColumns().addAll(c1,c2,c3,c4,c5,c6,c7);
        return tv;
    }

    private void handle(String cmd) {
        switch (cmd) {
            case "report":           showReportDialog();           break;
            case "view":             refresh();                    break;
            case "track":            showTrackDialog();            break;
            case "confirmArrival":   showConfirmArrivalDialog();   break;
            case "confirmResolution":showConfirmResolutionDialog();break;
        }
    }

    private void showReportDialog() {
        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Report Incident"); dlg.setWidth(500); dlg.setHeight(460);

        VBox root = new VBox(14); FX.applyRootStyle(root); root.setPadding(new Insets(22,26,22,26));

        ComboBox<String> typeBox = FX.combo();
        typeBox.getItems().addAll("FIRE","THEFT","ACCIDENT"); typeBox.getSelectionModel().selectFirst();

        ComboBox<String> locBox = FX.combo();
        locBox.getItems().addAll("CITY_CENTER","GREEN_VALLEY","WESTERN_BRIDGE","SEONS_ALLEY");
        locBox.getSelectionModel().selectFirst();

        TextArea desc = FX.textArea("Describe the incident (min 10 chars)", true);
        desc.setPrefRowCount(4);

        Button submit = FX.btn("Submit Incident Report", ThemeManager.accentRed());
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setOnAction(e -> {
            try {
                IncidentType type = IncidentType.valueOf(typeBox.getValue());
                MapLocation  loc  = MapLocation.valueOf(locBox.getValue());
                Incident inc = facade.reportIncident(citizen, type, loc, desc.getText());
                FX.info(dlg, "Incident reported!\nID: " + inc.getIncidentId() +
                    "\nStatus: " + inc.getStatus() + "\nAn admin will assign a team.");
                status("Reported: " + inc.getIncidentId()); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        root.getChildren().addAll(
            FX.dynLabel("Report New Incident", 16, true, ThemeManager::textPrim),
            FX.dynLabel("Admin will review and assign a team.", 12, false, ThemeManager::textPrim),
            FX.formRow("Incident Type:", typeBox),
            FX.formRow("Location:", locBox),
            FX.formRow("Description:", desc),
            submit);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private void showTrackDialog() {
        List<Incident> list = facade.getCitizenIncidents(citizen.getEmail());
        if (list.isEmpty()) { FX.info(this, "No incidents found."); return; }

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Track Incident"); dlg.setWidth(540); dlg.setHeight(460);

        VBox root = new VBox(12); FX.applyRootStyle(root); root.setPadding(new Insets(18));

        ComboBox<String> box = FX.combo();
        list.forEach(i -> box.getItems().add(i.getIncidentId())); box.getSelectionModel().selectFirst();

        TextArea detail = FX.textArea("", false); detail.setPrefRowCount(14);
        VBox.setVgrow(detail, Priority.ALWAYS);

        Runnable update = () -> {
            String sel = box.getValue();
            if (sel != null) { Incident i = facade.getIncidentById(sel); if (i!=null) detail.setText(buildDetail(i)); }
        };
        box.setOnAction(e -> update.run()); update.run();

        root.getChildren().addAll(FX.dynLabel("Track Incident",16,true,ThemeManager::textPrim),
            FX.formRow("Select Incident:", box), detail);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private void showConfirmArrivalDialog() {
        List<Incident> eligible = new ArrayList<>();
        for (Incident i : facade.getCitizenIncidents(citizen.getEmail()))
            if (i.isFirstReporter(citizen.getEmail()) &&
                i.isArrivedNotified() && i.getStatus() == IncidentStatus.TEAM_ASSIGNED)
                eligible.add(i);

        if (eligible.isEmpty()) {
            FX.info(this, "No incidents awaiting arrival confirmation.\n" +
                "(You must be the first reporter AND the team must have marked arrival.)");
            return;
        }

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Confirm Team Arrival"); dlg.setWidth(520); dlg.setHeight(460);

        VBox root = new VBox(14); FX.applyRootStyle(root); root.setPadding(new Insets(22,26,22,26));

        ComboBox<String> box = FX.combo();
        eligible.forEach(i -> box.getItems().add(i.getIncidentId() + " | " + i.getType() +
            " | Team: " + (i.getAssignedTeam()!=null?i.getAssignedTeam().getTeamName():"N/A")));
        box.getSelectionModel().selectFirst();

        TextArea info = FX.textArea("", false); info.setPrefRowCount(3);
        Runnable updateInfo = () -> {
            int idx = box.getSelectionModel().getSelectedIndex();
            if (idx>=0 && eligible.get(idx).getAssignedTeam()!=null) {
                ResponseTeam t = eligible.get(idx).getAssignedTeam();
                info.setText("  Team    : "+t.getTeamName()+"\n  Captain : "+t.getTeamLeader()+"\n  Vehicle : "+t.getVehicleNumber());
            }
        };
        box.setOnAction(e -> updateInfo.run()); updateInfo.run();

        ComboBox<CitizenDisputeType> dispBox = FX.combo();
        dispBox.getItems().addAll(CitizenDisputeType.values());
        dispBox.setDisable(true);

        CheckBox raiseDisputeCheck = new CheckBox("Raise a dispute instead");
        raiseDisputeCheck.setStyle("-fx-text-fill:" + ThemeManager.toHex(ThemeManager.textPrim()) + ";");
        ThemeManager.addListener(() -> raiseDisputeCheck.setStyle("-fx-text-fill:" + ThemeManager.toHex(ThemeManager.textPrim()) + ";"));
        raiseDisputeCheck.setOnAction(e -> dispBox.setDisable(!raiseDisputeCheck.isSelected()));

        Button confirmBtn = FX.btn("✔ Confirm Arrival", ThemeManager.success());
        Button submitBtn  = FX.btn("✗ Submit Dispute", ThemeManager.accentRed());
        confirmBtn.setMaxWidth(Double.MAX_VALUE); submitBtn.setMaxWidth(Double.MAX_VALUE);

        confirmBtn.setOnAction(e -> {
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = eligible.get(idx).getIncidentId();
            try {
                facade.citizenConfirmArrival(incId, citizen);
                FX.info(dlg, "Arrival confirmed! Incident is now IN PROGRESS.");
                status("Arrival confirmed: "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        submitBtn.setOnAction(e -> {
            if (!raiseDisputeCheck.isSelected()) { FX.error(dlg, "Check 'Raise a dispute' and select a reason."); return; }
            CitizenDisputeType dtype = dispBox.getValue();
            if (dtype==null) { FX.error(dlg, "Select a dispute reason."); return; }
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = eligible.get(idx).getIncidentId();
            try {
                facade.raiseCitizenDispute(incId, citizen, dtype, "CONFIRM_ARRIVAL");
                FX.info(dlg, "Dispute raised: "+dtype.getLabel()+"\nAdmin has been notified.");
                status("Dispute raised: "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        HBox btns = new HBox(10, confirmBtn, submitBtn); btns.setFillHeight(true);
        HBox.setHgrow(confirmBtn, Priority.ALWAYS); HBox.setHgrow(submitBtn, Priority.ALWAYS);

        root.getChildren().addAll(
            FX.dynLabel("Confirm Team Arrival", 16, true, ThemeManager::textPrim),
            FX.formRow("Select Incident:", box),
            FX.formRow("Team Details:", info),
            raiseDisputeCheck,
            FX.formRow("Dispute Reason:", dispBox),
            btns);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private void showConfirmResolutionDialog() {
        List<Incident> eligible = new ArrayList<>();
        for (Incident i : facade.getCitizenIncidents(citizen.getEmail()))
            if (i.isFirstReporter(citizen.getEmail()) &&
                i.isTeamMarkedResolved() && i.getStatus() == IncidentStatus.IN_PROGRESS)
                eligible.add(i);

        if (eligible.isEmpty()) {
            FX.info(this, "No incidents awaiting resolution confirmation.\n" +
                "(You must be the first reporter AND the team must have marked resolved.)");
            return;
        }

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Confirm Incident Resolution"); dlg.setWidth(520); dlg.setHeight(420);

        VBox root = new VBox(14); FX.applyRootStyle(root); root.setPadding(new Insets(22,26,22,26));

        ComboBox<String> box = FX.combo();
        eligible.forEach(i -> box.getItems().add(i.getIncidentId()+" | "+i.getType()));
        box.getSelectionModel().selectFirst();

        ComboBox<CitizenDisputeType> dispBox = FX.combo();
        dispBox.getItems().addAll(CitizenDisputeType.values());
        dispBox.setDisable(true);

        CheckBox raiseDisputeCheck = new CheckBox("Not satisfied — raise dispute");
        raiseDisputeCheck.setStyle("-fx-text-fill:" + ThemeManager.toHex(ThemeManager.textPrim()) + ";");
        ThemeManager.addListener(() -> raiseDisputeCheck.setStyle("-fx-text-fill:" + ThemeManager.toHex(ThemeManager.textPrim()) + ";"));
        raiseDisputeCheck.setOnAction(e -> dispBox.setDisable(!raiseDisputeCheck.isSelected()));

        Button resolveBtn = FX.btn("✔ Confirm Resolved", ThemeManager.success());
        Button disputeBtn = FX.btn("✗ Submit Dispute", ThemeManager.accentRed());
        resolveBtn.setMaxWidth(Double.MAX_VALUE); disputeBtn.setMaxWidth(Double.MAX_VALUE);

        resolveBtn.setOnAction(e -> {
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = eligible.get(idx).getIncidentId();
            try {
                facade.citizenConfirmResolution(incId, citizen);
                int pts = facade.getRewardPoints(citizen.getEmail());
                FX.info(dlg, "Incident resolved! 🎁 +10 reward points.\nYour total: "+pts+" pts");
                status("Resolved: "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        disputeBtn.setOnAction(e -> {
            if (!raiseDisputeCheck.isSelected()) { FX.error(dlg, "Check 'raise dispute' and select a reason."); return; }
            CitizenDisputeType dtype = dispBox.getValue();
            if (dtype==null) { FX.error(dlg, "Select a dispute reason."); return; }
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = eligible.get(idx).getIncidentId();
            try {
                facade.raiseCitizenDispute(incId, citizen, dtype, "CONFIRM_RESOLUTION");
                FX.info(dlg, "Dispute raised: "+dtype.getLabel());
                status("Dispute raised: "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        HBox btns = new HBox(10, resolveBtn, disputeBtn);
        HBox.setHgrow(resolveBtn, Priority.ALWAYS); HBox.setHgrow(disputeBtn, Priority.ALWAYS);

        root.getChildren().addAll(
            FX.dynLabel("Confirm Incident Resolution", 16, true, ThemeManager::textPrim),
            FX.dynLabel("Has the issue been fully resolved?", 12, false, ThemeManager::textPrim),
            FX.formRow("Select Incident:", box),
            raiseDisputeCheck,
            FX.formRow("Dispute Reason:", dispBox),
            btns);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private String buildDetail(Incident inc) {
        StringBuilder sb = new StringBuilder();
        sb.append("===================================\n  INCIDENT DETAILS\n===================================\n");
        sb.append("  ID          : ").append(inc.getIncidentId()).append("\n");
        sb.append("  Type        : ").append(inc.getType()).append("\n");
        sb.append("  Location    : ").append(inc.getLocation()).append("\n");
        sb.append("  Status      : ").append(inc.getStatus()).append("\n");
        sb.append("  Reported At : ").append(inc.getFormattedTimestamp()).append("\n");
        sb.append("  Description : ").append(inc.getDescription()).append("\n");
        int rn = inc.getReporterNumber(citizen.getEmail());
        sb.append("  Your Role   : ").append(rn > 0 ? "Reporter " + rn + (rn==1?" (First Reporter)":"") : "—").append("\n");
        if (inc.getAssignedTeam() != null) {
            sb.append("-----------------------------------\n  ASSIGNED TEAM\n");
            sb.append("  Name    : ").append(inc.getAssignedTeam().getTeamName()).append("\n");
            sb.append("  Leader  : ").append(inc.getAssignedTeam().getTeamLeader()).append("\n");
            sb.append("  Vehicle : ").append(inc.getAssignedTeam().getVehicleNumber()).append("\n");
        } else sb.append("-----------------------------------\n  No team assigned yet.\n");
        if (inc.isDisputeRaised())
            sb.append("-----------------------------------\n  DISPUTE: ").append(inc.getDisputeNote())
              .append("\n  Resolved: ").append(inc.isDisputeResolved()).append("\n");
        sb.append("===================================\n");
        return sb.toString();
    }

    private void refresh() {
        List<Incident> list = facade.getCitizenIncidents(citizen.getEmail());
        table.getItems().setAll(list);
    }
    private void status(String m) { statusBar.setText(" " + m); }

    @Override public void onIncidentUpdated(Incident i) {
    Platform.runLater(() -> {
        refresh();
        if (i.isArrivedNotified()
                && i.getStatus() == IncidentStatus.TEAM_ASSIGNED
                && i.isFirstReporter(citizen.getEmail())) {
            FX.info(this, "The response team has arrived at your incident!\n"
                    + "Please go to 'Confirm Arrival' to confirm.");
        }
    });
}
    @Override public void onMapUpdated(MapLocation l, IncidentStatus s){ }
    @Override public void onDisputeRaised(Incident i)                 { Platform.runLater(this::refresh); }
}


// ADMIN LOGIN
class AdminLoginScreen extends Stage {
    private final Stage parent;
    private TextField nameF, workIdF;
    private PasswordField passF;

    public AdminLoginScreen(Stage parent) {
        this.parent = parent;
        setTitle("Admin Login");
        setWidth(500);
        setHeight(580);
        initStyle(StageStyle.DECORATED);
        initOwner(parent);
        buildUI();
    }

    private void buildUI() {
        VBox root = new VBox(0); FX.applyRootStyle(root); root.setPadding(new Insets(0));

        Button back = new Button("← Back");
        String backBase =
            "-fx-background-color: transparent;" +
            "-fx-border-color: #ea7c14;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: #ea7c14;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 6 14 6 14;" +
            "-fx-cursor: hand;";
        String backHover =
            "-fx-background-color: #ea7c14;" +
            "-fx-border-color: #ea7c14;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 6 14 6 14;" +
            "-fx-cursor: hand;";
        back.setStyle(backBase);
        back.setOnMouseEntered(e -> back.setStyle(backHover));
        back.setOnMouseExited(e -> back.setStyle(backBase));
        back.setOnAction(e -> close());

        Label icon  = FX.label("ADMIN LOGIN", 32, true, ThemeManager.accentOrange());
        icon.setAlignment(Pos.CENTER);
        Label title = FX.dynLabel("ADMIN LOGIN", 20, true, ThemeManager::textPrim);
        Label sub   = FX.dynLabel("Authorized personnel only", 12, true, ThemeManager::textSec);

        nameF   = FX.field("Full name");
        workIdF = FX.field("e.g. ADM001");
        passF   = FX.passField();
        nameF.setMaxWidth(Double.MAX_VALUE);
        workIdF.setMaxWidth(Double.MAX_VALUE);
        passF.setMaxWidth(Double.MAX_VALUE);

        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        String loginBase =
            "-fx-background-color: #ea7c14;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 0;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(234,124,20,0.4), 10, 0.3, 0, 2);";
        String loginHover =
            "-fx-background-color: #f59232;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 0;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(234,124,20,0.7), 16, 0.4, 0, 4);";
        loginBtn.setStyle(loginBase);
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(loginHover));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(loginBase));
        FX.addClickAnim(loginBtn);
        loginBtn.setOnAction(e -> doLogin());

        VBox card = FX.card(
            FX.formRow("Full Name:", nameF),
            FX.formRow("Password:", passF),
            FX.formRow("Work ID:", workIdF),
            loginBtn);
        card.setMaxWidth(380);

        HBox topBar = new HBox(back);
        topBar.setAlignment(Pos.CENTER_RIGHT);

        // ── Logo top-left
        Node adminLogoCorner = FX.logoWidget(38);
        HBox adminLogoBar = new HBox(adminLogoCorner);
        adminLogoBar.setAlignment(Pos.CENTER_LEFT);
        adminLogoBar.setPadding(new Insets(0, 0, 8, 0));
        adminLogoBar.setStyle("-fx-background-color:transparent;");

        VBox center = new VBox(20);
        center.getChildren().addAll(adminLogoBar, icon, title, sub, card, topBar);
        center.setAlignment(Pos.TOP_CENTER);
        center.setMaxWidth(420);

        StackPane wrapper = new StackPane(center);
        wrapper.setAlignment(Pos.TOP_CENTER);
        wrapper.setPadding(new Insets(36, 0, 28, 0));
        VBox.setVgrow(wrapper, Priority.ALWAYS);
        root.getChildren().add(wrapper);

        setScene(new Scene(root));
    }

    private void doLogin() {
        try {
            Admin admin = SystemFacade.getInstance().loginAdmin(
                nameF.getText(), passF.getText(), workIdF.getText());
            new AdminDashboard(admin).show(); parent.close(); close();
        } catch (Exception ex) { FX.error(this, ex.getMessage()); }
    }
}

// ADMIN DASHBOARD

class AdminDashboard extends Stage implements SystemObserver {
    private final Admin admin;
    private final SystemFacade facade = SystemFacade.getInstance();
    private TableView<Incident> table;
    private Label statusBar;

    public AdminDashboard(Admin admin) {
        this.admin = admin;
        facade.addObserver(this);
        setTitle("Admin Dashboard — " + admin.getName());
        setWidth(1280); setHeight(820);
        initStyle(StageStyle.DECORATED);
        setOnHidden(e -> facade.removeObserver(this));
        buildUI(); refresh();
    }

    private void buildUI() {
        BorderPane root = new BorderPane();
        FX.applyRootStyle(root);

        root.setTop(new TopBar("Admin Control Center",
            admin.getName() + "  |  ID: " + admin.getWorkId(),
            () -> { facade.removeObserver(this); new RoleSelectionScreen().show(); close(); }));

        root.setLeft(buildSidebar());
        root.setCenter(buildCenter());

        statusBar = FX.dynLabel(" Ready", 11, false, ThemeManager::textMuted);
        HBox sb = new HBox(statusBar); FX.applyPanelStyle(sb);
        sb.setPadding(new Insets(4,12,4,12));
        root.setBottom(sb);
        FX.fadeIn(root); setScene(new Scene(root));
    }

    private VBox buildSidebar() {
        VBox side = new VBox(8);
        FX.applyPanelStyle(side);
        side.setPadding(new Insets(20,12,20,12));
        side.setPrefWidth(210);
        side.setStyle(side.getStyle() + "-fx-border-color:" + ThemeManager.toHex(ThemeManager.border()) + ";-fx-border-width:0 1 0 0;");
        ThemeManager.addListener(() -> side.setStyle(ThemeManager.panelStyle() +
            "-fx-border-color:" + ThemeManager.toHex(ThemeManager.border()) + ";-fx-border-width:0 1 0 0;"));

        side.getChildren().add(FX.dynLabel("ADMIN ACTIONS", 10, true, ThemeManager::textMuted));

        // Admin sidebar uses orange hover via sideBtnAdmin
        String[][] actions = {
            {"All Incidents","all"},{"Re-Assign Team","assign"},{"Auto Dispatch","auto"},
            {"Resolve Incident","resolve"},{"Refresh Live Data","monitor"},
            {"Handle Disputes","disputes"},{"View All Teams","teams"}
        };
        for (String[] a : actions) {
            Button b = FX.sideBtnAdmin(a[0]);
            String cmd = a[1];
            b.setOnAction(e -> handle(cmd));
            side.getChildren().add(b);
        }

        side.getChildren().add(FX.vSpacer());
        // Legend in admin sidebar
        side.getChildren().add(LegendPanel.build());

        VBox ic = FX.card(
            FX.dynLabel("LOGGED IN", 10, true, ThemeManager::textMuted),
            FX.dynLabel(admin.getName(), 12, false, ThemeManager::textPrim),
            FX.label("ID: "+admin.getWorkId(), 11, false, ThemeManager.accentBlue()));
        side.getChildren().add(ic);
        return side;
    }

    @SuppressWarnings("unchecked")
    private SplitPane buildCenter() {
        table = new TableView<>();
        table.setStyle(ThemeManager.tableStyle()); table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        ThemeManager.addListener(() -> table.setStyle(ThemeManager.tableStyle()));

        TableColumn<Incident,String> c1 = new TableColumn<>("Incident ID");  c1.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIncidentId()));
        TableColumn<Incident,String> c2 = new TableColumn<>("Type");         c2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType().name()));
        TableColumn<Incident,String> c3 = new TableColumn<>("Location");     c3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLocation().name()));
        TableColumn<Incident,String> c4 = new TableColumn<>("Status");       c4.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().name()));
        TableColumn<Incident,String> c5 = new TableColumn<>("Reported At");  c5.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFormattedTimestamp()));
        TableColumn<Incident,String> c6 = new TableColumn<>("Team");
        c6.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAssignedTeam()!=null?d.getValue().getAssignedTeam().getTeamName():"Unassigned"));
        TableColumn<Incident,String> c7 = new TableColumn<>("Citizens");     c7.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getLinkedCitizens().size())));
        TableColumn<Incident,String> c8 = new TableColumn<>("Dispute");
        c8.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isDisputeRaised()?(d.getValue().isDisputeResolved()?"Resolved":"OPEN"):"None"));

        c4.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty||item==null) { setText(null); setStyle(""); return; }
                setText(item);
                try { Color c = FX.statusColor(IncidentStatus.valueOf(item));
                      setStyle("-fx-text-fill:"+ThemeManager.toHex(c)+";-fx-font-weight:bold;"); }
                catch (Exception e) { setStyle(""); }
            }
        });

        table.getColumns().addAll(c1,c2,c3,c4,c5,c6,c7,c8);

        VBox tWrap = new VBox(4); FX.applyRootStyle(tWrap); tWrap.setPadding(new Insets(14));
        tWrap.getChildren().addAll(FX.dynLabel(" All Incidents",12,false,ThemeManager::textSec), table);
        VBox.setVgrow(table, Priority.ALWAYS);

        MapCanvas map = new MapCanvas(facade, 900, 300);
        StackPane mapWrap = new StackPane(map); FX.applyRootStyle(mapWrap); mapWrap.setPadding(new Insets(8));
        map.widthProperty().bind(mapWrap.widthProperty().subtract(16));
        map.heightProperty().bind(mapWrap.heightProperty().subtract(16));
        map.widthProperty().addListener((o,a,b)->map.draw());
        map.heightProperty().addListener((o,a,b)->map.draw());

        SplitPane sp = new SplitPane(tWrap, mapWrap);
        sp.setOrientation(Orientation.VERTICAL); sp.setDividerPositions(0.45);
        sp.setStyle("-fx-background-color:transparent;");
        return sp;
    }

    private void handle(String cmd) {
        switch (cmd) {
            case "all":      refresh();             break;
            case "assign":   showAssignDialog();    break;
            case "auto":     showAutoDispatch();    break;
            case "resolve":  showResolveDialog();   break;
            case "monitor":  doRefresh();           break;
            case "disputes": showDisputesDialog();  break;
            case "teams":    showTeamsDialog();     break;
        }
    }

    private void doRefresh() {
        refresh();
        facade.syncMapOnStartup();
        status("Live data refreshed — " + new java.util.Date());
    }

    private void showAssignDialog() {
        List<Incident> open = new ArrayList<>();
        for (Incident i : facade.getAllIncidents()) if (i.getStatus()!=IncidentStatus.RESOLVED) open.add(i);
        if (open.isEmpty()) { FX.info(this, "No open incidents."); return; }

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Re-Assign Team"); dlg.setWidth(540); dlg.setHeight(360);

        VBox root = new VBox(14); FX.applyRootStyle(root); root.setPadding(new Insets(22,26,22,26));

        ComboBox<String> iBox = FX.combo();
        open.forEach(i -> iBox.getItems().add(i.getIncidentId()+" | "+i.getType()+" @ "+i.getLocation()));
        iBox.getSelectionModel().selectFirst();

        ComboBox<String> tBox = FX.combo();
        Runnable upd = () -> {
            int si = iBox.getSelectionModel().getSelectedIndex(); if (si<0) return;
            tBox.getItems().clear();
            for (ResponseTeam t : facade.getAvailableTeams(open.get(si).getType()))
                tBox.getItems().add(t.getTeamName()+" | "+t.getTeamLeader());
            if (tBox.getItems().isEmpty()) tBox.getItems().add("No available teams");
            tBox.getSelectionModel().selectFirst();
        };
        iBox.setOnAction(e -> upd.run()); upd.run();

        Button assignBtn = FX.btn("Assign Team", ThemeManager.accentBlue());
        assignBtn.setMaxWidth(Double.MAX_VALUE);
        assignBtn.setOnAction(e -> {
            int si = iBox.getSelectionModel().getSelectedIndex(); if (si<0) return;
            String te = tBox.getValue();
            if (te==null||te.startsWith("No")) { FX.error(dlg,"No available team."); return; }
            String incId = open.get(si).getIncidentId();
            try {
                facade.assignTeam(incId, te.split(" \\| ")[0]);
                FX.info(dlg, "Team assigned to "+incId); status("Assigned -> "+incId);
                refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        root.getChildren().addAll(
            FX.dynLabel("Re-Assign / Override Team",16,true,ThemeManager::textPrim),
            FX.formRow("Select Incident:", iBox),
            FX.formRow("Available Teams:", tBox),
            assignBtn);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private void showAutoDispatch() {
        List<Incident> open = new ArrayList<>();
        for (Incident i : facade.getAllIncidents()) if (i.getStatus()==IncidentStatus.REPORTED) open.add(i);
        if (open.isEmpty()) { FX.info(this,"No unassigned incidents."); return; }

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Auto Dispatch"); dlg.setWidth(440); dlg.setHeight(260);

        VBox root = new VBox(14); FX.applyRootStyle(root); root.setPadding(new Insets(22,26,22,26));

        ComboBox<String> box = FX.combo();
        open.forEach(i -> box.getItems().add(i.getIncidentId()+" | "+i.getType()));
        box.getSelectionModel().selectFirst();

        Button btn = FX.btn("Auto Dispatch", ThemeManager.accentOrange());
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> {
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = open.get(idx).getIncidentId();
            try {
                ResponseTeam t = facade.autoDispatch(incId);
                FX.info(dlg,"Dispatched: "+t.getTeamName()+"\nLeader: "+t.getTeamLeader());
                status("Auto-dispatched "+t.getTeamName()+" -> "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        root.getChildren().addAll(FX.dynLabel("Auto Dispatch",16,true,ThemeManager::textPrim),
            FX.formRow("Select Incident:", box), btn);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private void showResolveDialog() {
        List<Incident> active = new ArrayList<>();
        for (Incident i : facade.getAllIncidents()) if (i.getStatus()!=IncidentStatus.RESOLVED) active.add(i);
        if (active.isEmpty()) { FX.info(this,"No active incidents."); return; }

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Resolve Incident"); dlg.setWidth(440); dlg.setHeight(260);

        VBox root = new VBox(14); FX.applyRootStyle(root); root.setPadding(new Insets(22,26,22,26));

        ComboBox<String> box = FX.combo();
        active.forEach(i -> box.getItems().add(i.getIncidentId()+" | "+i.getType()+" | "+i.getStatus()));
        box.getSelectionModel().selectFirst();

        Button btn = FX.btn("Force Resolve", ThemeManager.success());
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> {
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = active.get(idx).getIncidentId();
            if (!FX.confirm(dlg,"Mark "+incId+" as RESOLVED?")) return;
            try {
                facade.resolveIncident(incId);
                FX.info(dlg, incId+" resolved."); status("Resolved: "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        root.getChildren().addAll(FX.dynLabel("Force Resolve Incident",16,true,ThemeManager::textPrim),
            FX.formRow("Select Incident:", box), btn);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private void showDisputesDialog() {
        List<Incident> disp = new ArrayList<>(facade.getOpenDisputes());

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Disputes & Investigations"); dlg.setWidth(920); dlg.setHeight(580);

        TableView<Incident> dt = new TableView<>();
        dt.setStyle(ThemeManager.tableStyle()); dt.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        ThemeManager.addListener(() -> dt.setStyle(ThemeManager.tableStyle()));

        TableColumn<Incident,String> d1 = new TableColumn<>("Incident ID"); d1.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getIncidentId()));
        TableColumn<Incident,String> d2 = new TableColumn<>("Type");        d2.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getType().name()));
        TableColumn<Incident,String> d3 = new TableColumn<>("Status");      d3.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getStatus().name()));
        TableColumn<Incident,String> d4 = new TableColumn<>("Dispute Note");d4.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getDisputeNote()!=null?d.getValue().getDisputeNote():""));
        TableColumn<Incident,String> d5 = new TableColumn<>("Reporter");
        d5.setCellValueFactory(d -> {
            Incident i = d.getValue();
            String r = i.getLinkedCitizens().isEmpty()?"N/A":i.getLinkedCitizens().get(0).getName()+" <"+i.getLinkedCitizens().get(0).getEmail()+">";
            return new SimpleStringProperty(r);
        });
        dt.getColumns().addAll(Arrays.asList(d1, d2, d3, d4,d5));
        dt.getItems().setAll(disp);

        TextArea detail = FX.textArea("",false); detail.setPrefRowCount(5);
        dt.getSelectionModel().selectedItemProperty().addListener((o,a,b) -> {
            if (b!=null) detail.setText("  ID     : "+b.getIncidentId()+"\n  Note   : "+b.getDisputeNote()+"\n  Status : "+b.getStatus()+"\n  Citizens: "+b.getLinkedCitizens().size());
        });

        Button validBtn   = FX.btn("✔ Mark Valid", ThemeManager.success());
        Button invalidBtn = FX.btn("✘ Invalid → Penalize", ThemeManager.accentRed());
        Button warnBtn    = FX.btn("⚠ Issue Warning", ThemeManager.accentOrange());

        validBtn.setOnAction(e -> {
            Incident sel = dt.getSelectionModel().getSelectedItem();
            if (sel==null) { FX.error(dlg,"Select a dispute first."); return; }
            if (!FX.confirm(dlg,"Mark dispute VALID for "+sel.getIncidentId()+"?")) return;
            try { facade.resolveDispute(sel.getIncidentId()); disp.remove(sel); dt.getItems().setAll(disp); status("Resolved: "+sel.getIncidentId()); }
            catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });
        invalidBtn.setOnAction(e -> {
            Incident sel = dt.getSelectionModel().getSelectedItem();
            if (sel==null) { FX.error(dlg,"Select a dispute first."); return; }
            String who = sel.getLinkedCitizens().isEmpty()?"citizen":sel.getLinkedCitizens().get(0).getName();
            if (!FX.confirm(dlg,"Mark INVALID? "+who+" will be blocked.")) return;
            try { facade.markDisputeInvalid(sel.getIncidentId()); disp.remove(sel); dt.getItems().setAll(disp); status("Invalid: "+sel.getIncidentId()); }
            catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });
        warnBtn.setOnAction(e -> {
            Incident sel = dt.getSelectionModel().getSelectedItem();
            if (sel==null) { FX.error(dlg,"Select a dispute first."); return; }
            FX.info(dlg,"Warning issued for "+sel.getIncidentId()+". No penalty applied.");
        });

        HBox btns = new HBox(10, validBtn, warnBtn, invalidBtn); btns.setPadding(new Insets(8,0,0,0));

        VBox root = new VBox(12);
        FX.applyRootStyle(root); root.setPadding(new Insets(18));
        root.getChildren().addAll(
            FX.dynLabel("Disputes & Investigations ("+disp.size()+" open)",16,true,ThemeManager::textPrim),
            dt, detail, btns);
        VBox.setVgrow(dt, Priority.ALWAYS);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    @SuppressWarnings("unchecked")
    private void showTeamsDialog() {
        List<ResponseTeam> teams = facade.getAllTeams();

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("All Teams"); dlg.setWidth(800); dlg.setHeight(440);

        TableView<ResponseTeam> tt = new TableView<>();
        tt.setStyle(ThemeManager.tableStyle()); tt.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        ThemeManager.addListener(() -> tt.setStyle(ThemeManager.tableStyle()));

        TableColumn<ResponseTeam,String> t1 = new TableColumn<>("Team Name");  t1.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getTeamName()));
        TableColumn<ResponseTeam,String> t2 = new TableColumn<>("Type");       t2.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getTeamType()));
        TableColumn<ResponseTeam,String> t3 = new TableColumn<>("Category");   t3.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getCategory().name()));
        TableColumn<ResponseTeam,String> t4 = new TableColumn<>("Leader");     t4.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getTeamLeader()));
        TableColumn<ResponseTeam,String> t5 = new TableColumn<>("Vehicle");    t5.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getVehicleNumber()));
        TableColumn<ResponseTeam,String> t6 = new TableColumn<>("Available");  t6.setCellValueFactory(d->new SimpleStringProperty(d.getValue().isAvailable()?"Yes":"Busy"));
        tt.getColumns().addAll(t1,t2,t3,t4,t5,t6); tt.getItems().setAll(teams);

        VBox root = new VBox(12); FX.applyRootStyle(root); root.setPadding(new Insets(18));
        root.getChildren().addAll(FX.dynLabel("All Teams",16,true,ThemeManager::textPrim), tt);
        VBox.setVgrow(tt, Priority.ALWAYS);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private void refresh() { table.getItems().setAll(facade.getAllIncidents()); }
    private void status(String m) { statusBar.setText(" "+m); }

    @Override public void onIncidentUpdated(Incident i)                { Platform.runLater(this::refresh); }
    @Override public void onMapUpdated(MapLocation l, IncidentStatus s){ }
    @Override public void onDisputeRaised(Incident i)                  { Platform.runLater(this::refresh); }
}


// TEAM LOGIN  

class TeamLoginScreen extends Stage {
    private final Stage parent;

    public TeamLoginScreen(Stage parent) {
        this.parent = parent;
        setTitle("Team Selection");
        setWidth(520);
        setHeight(460);
        initStyle(StageStyle.DECORATED);
        initOwner(parent);
        buildUI();
    }

    private void buildUI() {
       
        StackPane root = new StackPane();
        FX.applyRootStyle(root);

        VBox center = new VBox(0);
        center.setAlignment(Pos.CENTER);
        center.setMaxWidth(400);
        center.setPadding(new Insets(48, 40, 32, 40));

        Label badge = new Label("🛡");
        badge.setFont(Font.font("Segoe UI", 42));
        badge.setAlignment(Pos.CENTER);
        badge.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(badge, new Insets(0, 0, 10, 0));

        
        Label title = new Label("TEAM");
        title.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);
        Runnable titleColor = () -> title.setTextFill(ThemeManager.textPrim());
        titleColor.run();
        ThemeManager.addListener(titleColor);
        VBox.setMargin(title, new Insets(0, 0, 4, 0));

        
        Label sub = new Label("Select your assigned team to continue");
        sub.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
        sub.setAlignment(Pos.CENTER);
        sub.setMaxWidth(Double.MAX_VALUE);
        Runnable subColor = () -> sub.setTextFill(ThemeManager.textSec());
        subColor.run();
        ThemeManager.addListener(subColor);
        VBox.setMargin(sub, new Insets(0, 0, 28, 0));

        
        Label fieldLabel = new Label("Select Your Team");
        fieldLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));
        Runnable fieldLabelColor = () -> fieldLabel.setTextFill(ThemeManager.textSec());
        fieldLabelColor.run();
        ThemeManager.addListener(fieldLabelColor);


        List<ResponseTeam> teams = SystemFacade.getInstance().getAllTeams();
        ComboBox<String> teamBox = new ComboBox<>();
        teamBox.setMaxWidth(Double.MAX_VALUE);
        teams.forEach(t -> teamBox.getItems().add(t.getTeamName()));
        teamBox.getSelectionModel().selectFirst();

    
        Runnable applyComboStyle = () -> {
            teamBox.setStyle(
                "-fx-background-color:" + ThemeManager.toHex(ThemeManager.field()) + ";" +
                "-fx-text-fill:" + ThemeManager.toHex(ThemeManager.textPrim()) + ";" +
                "-fx-border-color: #2563eb;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 10 14;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-font-family: 'Segoe UI';"
            );
        };
        applyComboStyle.run();
        ThemeManager.addListener(applyComboStyle);
        teamBox.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
                    setStyle(
                        "-fx-text-fill:" + ThemeManager.toHex(ThemeManager.textPrim()) + ";" +
                        "-fx-background-color:" + ThemeManager.toHex(ThemeManager.field()) + ";" +
                        "-fx-padding: 8 14;"
                    );
                    setOnMouseEntered(e -> setStyle(
                        "-fx-text-fill: #ffffff;" +
                        "-fx-background-color: #2563eb;" +
                        "-fx-padding: 8 14;"
                    ));
                    setOnMouseExited(e -> setStyle(
                        "-fx-text-fill:" + ThemeManager.toHex(ThemeManager.textPrim()) + ";" +
                        "-fx-background-color:" + ThemeManager.toHex(ThemeManager.field()) + ";" +
                        "-fx-padding: 8 14;"
                    ));
                }
            }
        });
        
        teamBox.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
                    setStyle("-fx-text-fill:" + ThemeManager.toHex(ThemeManager.textPrim()) + ";" +
                             "-fx-background-color: transparent;");
                }
            }
        });

        VBox fieldBlock = new VBox(6, fieldLabel, teamBox);
        fieldBlock.setFillWidth(true);
        VBox.setMargin(fieldBlock, new Insets(0, 0, 24, 0));

      
        Button loginBtn = new Button("Enter Dashboard  →");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        String loginBase =
            "-fx-background-color: #2563eb;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 12 0;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(37,99,235,0.45), 12, 0.3, 0, 3);";
        String loginHover =
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 12 0;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(59,130,246,0.65), 18, 0.4, 0, 5);";
        loginBtn.setStyle(loginBase);
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(loginHover));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(loginBase));
        FX.addClickAnim(loginBtn);
        loginBtn.setOnAction(e -> {
            String sel = teamBox.getValue();
            if (sel == null || sel.isEmpty()) { FX.error(this, "Please select a team."); return; }
            ResponseTeam chosen = null;
            for (ResponseTeam t : teams) if (t.getTeamName().equals(sel)) { chosen = t; break; }
            if (chosen == null) { FX.error(this, "Team not found."); return; }
            new TeamDashboard(chosen).show(); parent.close(); close();
        });

        center.getChildren().addAll(badge, title, sub, fieldBlock, loginBtn);

        Button back = new Button("← Back");
        String backBase =
            "-fx-background-color: transparent;" +
            "-fx-border-color: #2563eb;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: #2563eb;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 5 12 5 12;" +
            "-fx-cursor: hand;";
        String backHover =
            "-fx-background-color: #2563eb;" +
            "-fx-border-color: #2563eb;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 5 12 5 12;" +
            "-fx-cursor: hand;";
        back.setStyle(backBase);
        back.setOnMouseEntered(e -> back.setStyle(backHover));
        back.setOnMouseExited(e -> back.setStyle(backBase));
        back.setOnAction(e -> close());

 
        Node teamLogo = FX.logoWidget(38);
        StackPane.setAlignment(teamLogo, Pos.TOP_LEFT);
        StackPane.setMargin(teamLogo, new Insets(14, 0, 0, 18));

   
        StackPane.setAlignment(back, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(back, new Insets(0, 20, 16, 0));
        StackPane.setAlignment(center, Pos.CENTER);

        root.getChildren().addAll(center, back, teamLogo);

        FX.fadeIn(root);
        setScene(new Scene(root));
    }
}


// TEAM DASHBOARD

class TeamDashboard extends Stage implements SystemObserver {
    private final ResponseTeam team;
    private final SystemFacade facade = SystemFacade.getInstance();
    private TableView<Incident> table;
    private Label statusBar;

    public TeamDashboard(ResponseTeam team) {
        this.team = team;
        facade.addObserver(this);
        setTitle("Team Dashboard — " + team.getTeamName());
        setWidth(1100); setHeight(760);
        initStyle(StageStyle.DECORATED);
        setOnHidden(e -> facade.removeObserver(this));
        buildUI(); refresh();
    }

    private void buildUI() {
        BorderPane root = new BorderPane(); FX.applyRootStyle(root);

        root.setTop(new TopBar("Team Portal",
            team.getTeamName()+"  |  Leader: "+team.getTeamLeader()+"  |  "+team.getTeamType(),
            () -> { facade.removeObserver(this); new RoleSelectionScreen().show(); close(); }));

        root.setLeft(buildSidebar());
        root.setCenter(buildCenter());

        statusBar = FX.dynLabel(" Ready",11,false,ThemeManager::textMuted);
        HBox sb = new HBox(statusBar); FX.applyPanelStyle(sb); sb.setPadding(new Insets(4,12,4,12));
        root.setBottom(sb);
        FX.fadeIn(root); setScene(new Scene(root));
    }

    private VBox buildSidebar() {
        VBox side = new VBox(8); FX.applyPanelStyle(side);
        side.setPadding(new Insets(20,12,20,12)); side.setPrefWidth(200);
        side.setStyle(side.getStyle()+"-fx-border-color:"+ThemeManager.toHex(ThemeManager.border())+";-fx-border-width:0 1 0 0;");
        ThemeManager.addListener(()->side.setStyle(ThemeManager.panelStyle()+"-fx-border-color:"+ThemeManager.toHex(ThemeManager.border())+";-fx-border-width:0 1 0 0;"));

        side.getChildren().add(FX.dynLabel("TEAM ACTIONS",10,true,ThemeManager::textMuted));

    
        String[][] actions = {
            {"View Assigned Jobs","view"},
            {"Mark Arrival","arrival"},
            {"Incident Resolved","resolve"},
            {"View Detail","detail"}
        };

        for (String[] action : actions) {
            Button b = FX.sideBtnTeam(action[0]);
            String cmd = action[1];
            b.setOnAction(e -> handle(cmd));
            FX.addClickAnim(b);
            side.getChildren().add(b);
        }

        side.getChildren().add(FX.vSpacer());

        // Legend in sidebar
        side.getChildren().add(LegendPanel.build());

        VBox ic = FX.card(
            FX.dynLabel("TEAM INFO",10,true,ThemeManager::textMuted),
            FX.dynLabel(team.getTeamName(),12,false,ThemeManager::textPrim),
            FX.label(team.getTeamType(),11,false,ThemeManager.accentBlue()),
            FX.dynLabel("Vehicle: "+team.getVehicleNumber(),11,false,ThemeManager::textSec));
        side.getChildren().add(ic);
        return side;
    }

    @SuppressWarnings("unchecked")
    private SplitPane buildCenter() {
        table = new TableView<>();
        table.setStyle(ThemeManager.tableStyle()); table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        ThemeManager.addListener(()->table.setStyle(ThemeManager.tableStyle()));

        TableColumn<Incident,String> c1 = new TableColumn<>("Incident ID"); c1.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getIncidentId()));
        TableColumn<Incident,String> c2 = new TableColumn<>("Type");        c2.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getType().name()));
        TableColumn<Incident,String> c3 = new TableColumn<>("Location");    c3.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getLocation().name()));
        TableColumn<Incident,String> c4 = new TableColumn<>("Status");      c4.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getStatus().name()));
        TableColumn<Incident,String> c5 = new TableColumn<>("Reported At"); c5.setCellValueFactory(d->new SimpleStringProperty(d.getValue().getFormattedTimestamp()));
        TableColumn<Incident,String> c6 = new TableColumn<>("Description");
        c6.setCellValueFactory(d -> { String desc = d.getValue().getDescription(); return new SimpleStringProperty(desc.length()>40?desc.substring(0,40)+"...":desc); });

        c4.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item,empty);
                if (empty||item==null){setText(null);setStyle("");return;}
                setText(item);
                try { Color c=FX.statusColor(IncidentStatus.valueOf(item)); setStyle("-fx-text-fill:"+ThemeManager.toHex(c)+";-fx-font-weight:bold;"); }
                catch(Exception e){setStyle("");}
            }
        });

        table.getColumns().addAll(c1,c2,c3,c4,c5,c6);

        VBox tWrap = new VBox(4); FX.applyRootStyle(tWrap); tWrap.setPadding(new Insets(14));
        tWrap.getChildren().addAll(FX.dynLabel(" Assigned Incidents",12,false,ThemeManager::textSec),table);
        VBox.setVgrow(table,Priority.ALWAYS);

        MapCanvas map = new MapCanvas(facade,900,300);
        StackPane mapWrap = new StackPane(map); FX.applyRootStyle(mapWrap); mapWrap.setPadding(new Insets(8));
        map.widthProperty().bind(mapWrap.widthProperty().subtract(16));
        map.heightProperty().bind(mapWrap.heightProperty().subtract(16));
        map.widthProperty().addListener((o,a,b)->map.draw());
        map.heightProperty().addListener((o,a,b)->map.draw());

        SplitPane sp = new SplitPane(tWrap,mapWrap);
        sp.setOrientation(Orientation.VERTICAL); sp.setDividerPositions(0.45);
        sp.setStyle("-fx-background-color:transparent;");
        return sp;
    }

    private void handle(String cmd) {
        switch (cmd) {
            case "view":    refresh();            break;
            case "arrival": markArrival();        break;
            case "resolve": requestResolution();  break;
            case "detail":  showDetail();         break;
        }
    }

    private void markArrival() {
        List<Incident> eligible = new ArrayList<>();
        for (Incident i : facade.getTeamIncidents(team.getTeamName()))
            if (i.getStatus()==IncidentStatus.TEAM_ASSIGNED && !i.isArrivedNotified() && i.isAssignedTeam(team.getTeamName()))
                eligible.add(i);

        if (eligible.isEmpty()) { FX.info(this,"No incidents awaiting arrival marking."); return; }

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Mark Arrival"); dlg.setWidth(500); dlg.setHeight(400);

        VBox root = new VBox(14); FX.applyRootStyle(root); root.setPadding(new Insets(22,26,22,26));

        ComboBox<String> box = FX.combo();
        eligible.forEach(i -> box.getItems().add(i.getIncidentId()+" | "+i.getLocation()));
        box.getSelectionModel().selectFirst();

        ComboBox<TeamDisputeType> dispBox = FX.combo();
        dispBox.getItems().addAll(TeamDisputeType.values());
        dispBox.setDisable(true);

        CheckBox raiseDisputeCheck = new CheckBox("Raise a dispute instead");
        raiseDisputeCheck.setStyle("-fx-text-fill:"+ThemeManager.toHex(ThemeManager.textPrim())+";");
        ThemeManager.addListener(()->raiseDisputeCheck.setStyle("-fx-text-fill:"+ThemeManager.toHex(ThemeManager.textPrim())+";"));
        raiseDisputeCheck.setOnAction(e -> dispBox.setDisable(!raiseDisputeCheck.isSelected()));

        Button markBtn    = FX.btn("✔ Mark Arrival", ThemeManager.success());
        Button disputeBtn = FX.btn("✗ Submit Dispute", ThemeManager.accentRed());
        markBtn.setMaxWidth(Double.MAX_VALUE); disputeBtn.setMaxWidth(Double.MAX_VALUE);

        markBtn.setOnAction(e -> {
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = eligible.get(idx).getIncidentId();
            if (!FX.confirm(dlg,"Mark arrival for "+incId+"? Citizen will be notified.")) return;
            try {
                facade.markArrival(incId, team.getTeamName());
                FX.info(dlg,"Arrival marked for: "+incId+"\nCitizen notified.");
                status("Arrival marked: "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });
        disputeBtn.setOnAction(e -> {
            if (!raiseDisputeCheck.isSelected()) { FX.error(dlg,"Check 'Raise a dispute' and select reason."); return; }
            TeamDisputeType dtype = dispBox.getValue();
            if (dtype==null) { FX.error(dlg,"Select dispute reason."); return; }
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = eligible.get(idx).getIncidentId();
            try {
                facade.raiseTeamDispute(incId, team.getTeamName(), dtype, "MARK_ARRIVAL");
                FX.info(dlg,"Dispute raised: "+dtype.getLabel());
                status("Dispute raised: "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        HBox btns = new HBox(10,markBtn,disputeBtn);
        HBox.setHgrow(markBtn,Priority.ALWAYS); HBox.setHgrow(disputeBtn,Priority.ALWAYS);

        root.getChildren().addAll(
            FX.dynLabel("Mark Arrival",16,true,ThemeManager::textPrim),
            FX.formRow("Select Incident:", box),
            raiseDisputeCheck,
            FX.formRow("Dispute Reason:", dispBox),
            btns);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private void requestResolution() {
        List<Incident> eligible = new ArrayList<>();
        for (Incident i : facade.getTeamIncidents(team.getTeamName()))
            if (i.getStatus()==IncidentStatus.IN_PROGRESS && !i.isTeamMarkedResolved() && i.isAssignedTeam(team.getTeamName()))
                eligible.add(i);

        if (eligible.isEmpty()) { FX.info(this,"No incidents in progress to mark resolved."); return; }

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Mark Resolved"); dlg.setWidth(500); dlg.setHeight(400);

        VBox root = new VBox(14); FX.applyRootStyle(root); root.setPadding(new Insets(22,26,22,26));

        ComboBox<String> box = FX.combo();
        eligible.forEach(i -> box.getItems().add(i.getIncidentId()+" | "+i.getType()));
        box.getSelectionModel().selectFirst();

        ComboBox<TeamDisputeType> dispBox = FX.combo();
        dispBox.getItems().addAll(TeamDisputeType.values());
        dispBox.setDisable(true);

        CheckBox raiseDisputeCheck = new CheckBox("Raise a dispute instead");
        raiseDisputeCheck.setStyle("-fx-text-fill:"+ThemeManager.toHex(ThemeManager.textPrim())+";");
        ThemeManager.addListener(()->raiseDisputeCheck.setStyle("-fx-text-fill:"+ThemeManager.toHex(ThemeManager.textPrim())+";"));
        raiseDisputeCheck.setOnAction(e -> dispBox.setDisable(!raiseDisputeCheck.isSelected()));

        Button resolveBtn = FX.btn("✔ Mark Resolved", ThemeManager.success());
        Button disputeBtn = FX.btn("✗ Submit Dispute", ThemeManager.accentRed());
        resolveBtn.setMaxWidth(Double.MAX_VALUE); disputeBtn.setMaxWidth(Double.MAX_VALUE);

        resolveBtn.setOnAction(e -> {
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = eligible.get(idx).getIncidentId();
            if (!FX.confirm(dlg,"Mark "+incId+" as resolved? Citizen will confirm.")) return;
            try {
                facade.teamMarkResolved(incId, team.getTeamName());
                FX.info(dlg,"Resolution requested. Waiting for citizen confirmation.");
                status("Resolution requested: "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });
        disputeBtn.setOnAction(e -> {
            if (!raiseDisputeCheck.isSelected()) { FX.error(dlg,"Check 'Raise a dispute' and select reason."); return; }
            TeamDisputeType dtype = dispBox.getValue();
            if (dtype==null) { FX.error(dlg,"Select dispute reason."); return; }
            int idx = box.getSelectionModel().getSelectedIndex(); if (idx<0) return;
            String incId = eligible.get(idx).getIncidentId();
            try {
                facade.raiseTeamDispute(incId, team.getTeamName(), dtype, "MARK_RESOLUTION");
                FX.info(dlg,"Dispute raised: "+dtype.getLabel());
                status("Dispute raised: "+incId); refresh(); dlg.close();
            } catch (Exception ex) { FX.error(dlg, ex.getMessage()); }
        });

        HBox btns = new HBox(10,resolveBtn,disputeBtn);
        HBox.setHgrow(resolveBtn,Priority.ALWAYS); HBox.setHgrow(disputeBtn,Priority.ALWAYS);

        root.getChildren().addAll(
            FX.dynLabel("Mark Incident Resolved",16,true,ThemeManager::textPrim),
            FX.formRow("Select Incident:", box),
            raiseDisputeCheck,
            FX.formRow("Dispute Reason:", dispBox),
            btns);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private void showDetail() {
        List<Incident> list = facade.getTeamIncidents(team.getTeamName());
        if (list.isEmpty()) { FX.info(this,"No assigned incidents."); return; }

        Stage dlg = new Stage(); dlg.initOwner(this); dlg.initModality(Modality.WINDOW_MODAL);
        dlg.setTitle("Incident Detail"); dlg.setWidth(520); dlg.setHeight(440);

        VBox root = new VBox(12); FX.applyRootStyle(root); root.setPadding(new Insets(18));

        ComboBox<String> box = FX.combo();
        list.forEach(i -> box.getItems().add(i.getIncidentId())); box.getSelectionModel().selectFirst();

        TextArea detail = FX.textArea("",false); detail.setPrefRowCount(14);
        VBox.setVgrow(detail, Priority.ALWAYS);

        Runnable upd = () -> { String s = box.getValue(); if (s!=null){ Incident i=facade.getIncidentById(s); if(i!=null) detail.setText(buildDetail(i)); } };
        box.setOnAction(e->upd.run()); upd.run();

        root.getChildren().addAll(FX.dynLabel("Incident Detail",16,true,ThemeManager::textPrim),
            FX.formRow("Select Incident:", box), detail);
        FX.fadeIn(root); dlg.setScene(new Scene(root)); dlg.showAndWait();
    }

    private String buildDetail(Incident inc) {
        StringBuilder sb = new StringBuilder();
        sb.append("===================================\n  INCIDENT DETAILS\n===================================\n");
        sb.append("  ID          : ").append(inc.getIncidentId()).append("\n");
        sb.append("  Type        : ").append(inc.getType()).append("\n");
        sb.append("  Location    : ").append(inc.getLocation()).append("\n");
        sb.append("  Status      : ").append(inc.getStatus()).append("\n");
        sb.append("  Reported At : ").append(inc.getFormattedTimestamp()).append("\n");
        sb.append("  Description : ").append(inc.getDescription()).append("\n");
        sb.append("===================================\n  Citizens Linked: ").append(inc.getLinkedCitizens().size()).append("\n");
        if (!inc.getLinkedCitizens().isEmpty())
            sb.append("  First Reporter: ").append(inc.getLinkedCitizens().get(0).getName()).append("\n");
        return sb.toString();
    }

    private void refresh() { table.getItems().setAll(facade.getTeamIncidents(team.getTeamName())); }
    private void status(String m) { statusBar.setText(" "+m); }

    @Override public void onIncidentUpdated(Incident i)               { Platform.runLater(this::refresh); }
    @Override public void onMapUpdated(MapLocation l, IncidentStatus s){ }
    @Override public void onDisputeRaised(Incident i)                 { Platform.runLater(this::refresh); }
}


// MAIN 

public class UILayer extends Application {
    @Override
    public void start(Stage primaryStage) {
        RoleSelectionScreen screen = new RoleSelectionScreen();
        screen.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}