package view;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;
import model.GameController;
import scene.*;

public class Controller {
    @FXML private AnchorPane gamePane;
    private GameController gameController;
    private Label labelContinue;
    private boolean checkNewGame;

    @FXML
    private void initialize() {
        gameController = new GameController();
        gameController.getTankView = tankColour -> TankView.get(gamePane, tankColour);
        gameController.getShotView = () -> new ShotView(gamePane);
        gameController.getPlayImageView = (url) -> new PlayImageView(gamePane, url);
        gameController.onGameOver = (win) -> gameOver(win);

        gamePane.setFocusTraversable(true);
        gamePane.layoutBoundsProperty().addListener((observable, oldValue, newValue) -> {
            gameController.setBounds(newValue.getMinX(), newValue.getMinY(), newValue.getWidth(), newValue.getHeight());
        });
        gamePane.setOnKeyPressed(event -> {
            if (checkNewGame && event.getCode() == KeyCode.SPACE)
                startNewGame();
        });
    }

    private void gameOver(boolean win) {
        Image image = new Image(win ? "file:resources/youWin.png" : "file:resources/gameOver.png");
        ImageView view = new ImageView(image);
        view.setLayoutX((gamePane.getWidth() - image.getWidth()) / 2);
        view.setLayoutY((gamePane.getHeight() - image.getHeight()) / 2 - image.getHeight());

        labelContinue = new Label("Press SPACE to continue new game.");
        labelContinue.setFont(new Font("Tahoma", 14.0));
        labelContinue.setTextFill(Color.web("#1e5a6b", 0.8));
        labelContinue.setPrefWidth(gamePane.getWidth());
        labelContinue.setAlignment(Pos.CENTER);
        labelContinue.setLayoutY(view.getLayoutY() + 80);
        gamePane.getChildren().add(view);

        FadeTransition ft = new FadeTransition(Duration.millis(2000), view);
        ft.setFromValue(0.1);
        ft.setToValue(1.0);
        ft.setCycleCount(1);
        ft.setAutoReverse(false);
        ft.setOnFinished(event -> {
            gamePane.getChildren().add(labelContinue);
            checkNewGame = true;
            gamePane.requestFocus();
        });
        ft.play();
    }

    public void handleWindowShownEvent(){
        startNewGame();
    }

    public void startNewGame() {
        checkNewGame = false;
        gamePane.getChildren().clear();
        gameController.startGame();
    }
}
