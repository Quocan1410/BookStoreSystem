package Controller;

import javafx.scene.Parent;
import javafx.stage.Stage;

public class SceneController {
    public static void setupDraggableStage(Parent root, Stage stage) {
        final double[] xOffset = {0};
        final double[] yOffset = {0};

        root.setOnMousePressed(event -> {
            xOffset[0] = event.getSceneX();
            yOffset[0] = event.getSceneY();
        });

        root.setOnMouseDragged(event -> {
            stage.setX(event.getScreenX() - xOffset[0]);
            stage.setY(event.getScreenY() - yOffset[0]);
            stage.setOpacity(0.8);
        });

        root.setOnMouseReleased(event -> stage.setOpacity(1));
    }
}
