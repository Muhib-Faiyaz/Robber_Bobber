package core.ui;

import core.entity.Kind;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import static com.almasb.fxgl.dsl.FXGL.addUINode;
import static com.almasb.fxgl.dsl.FXGL.getGameWorld;
import static com.almasb.fxgl.dsl.FXGL.getWorldProperties;

public class Hud {
    private final Text hint = new Text("Collect all coins, then reach the exit.");

    public void initUI() {
        int totalCoins = getGameWorld().getEntitiesByType(Kind.COIN).size();

        Text score = new Text();
        score.setFont(Font.font("Monospaced", FontWeight.BOLD, 22));
        score.setFill(Color.web("#FFD36A"));
        score.textProperty().bind(
                getWorldProperties().intProperty("score")
                        .asString("Coins %d / " + totalCoins)
        );

        hint.setFont(Font.font("Monospaced", 13));
        hint.setFill(Color.web("#F0E7D6"));
        hint.setWrappingWidth(300);

        VBox panel = new VBox(6, score, hint);
        panel.setPadding(new Insets(6, 9, 6, 9));
        panel.setStyle(
                "-fx-background-color: rgba(12, 18, 32, 0.80);" +
                "-fx-border-color: #B7853E;" +
                "-fx-border-width: 2;"
        );
        panel.setMouseTransparent(true);

        addUINode(panel, 16, 16);
    }

    public void setStatus(String message) {
        hint.setText(message);
    }
}