package scene;

import consts.TankColour;
import interfaces.ITank;
import javafx.animation.*;
import javafx.scene.image.*;
import javafx.scene.layout.Pane;
import javafx.util.*;

import java.awt.geom.*;

public class TankView extends ViewObject implements ITank {
    private ImageView imageBody;
    private ImageView imageHead;
    private RotateTransition rotationHead;
    private double initAngle = 90;

    private TankView(Pane parent, String bodyImageUrl, String headImageUrl){
        super(parent);
        this.imageHead = new ImageView(new Image(headImageUrl));
        this.imageBody = new ImageView(new Image(bodyImageUrl));

        getChildren().add(imageBody);
        getChildren().add(imageHead);

        Image image = imageBody.getImage();
        if (image != null)
            setPrefSize(image.getWidth(), image.getHeight());
    }

    public static TankView get(Pane parent, TankColour colour){
        switch (colour){
            case brown:
                return new TankView(parent,"file:resources/tx_body.png", "file:resources/tx_head.png");
            case green:
                return new TankView(parent, "file:resources/to_body.png", "file:resources/to_head.png");
        }
        return null;
    }

    @Override
    public void setPrefSize(double prefWidth, double prefHeight) {
        super.setPrefSize(prefWidth, prefHeight);

        if (imageHead != null){
            Image image = imageHead.getImage();
            imageHead.setLayoutX((prefWidth - (image != null ? image.getWidth() : 0)) / 2);
            imageHead.setLayoutY((prefHeight - (image != null ? image.getHeight() : 0)) / 2);
        }
        if (imageBody != null){
            Image image = imageBody.getImage();
            imageBody.setLayoutX((prefWidth - (image != null ? image.getWidth() : 0)) / 2);
            imageBody.setLayoutY((prefHeight - (image != null ? image.getHeight() : 0)) / 2);
        }
    }

    // region ITank interface
    @Override
    public void turnHead(double angle, boolean animate) {
        if (imageHead != null) {
            if (animate){
                rotationHead = new RotateTransition(Duration.millis(200), this);
                rotationHead.setByAngle(angle);
                rotationHead.setCycleCount(1);
                rotationHead.setAutoReverse(false);
                rotationHead.play();
            }
            else
                imageHead.setRotate(angle);
        }
    }

    @Override
    public void turnBody(double angle, boolean animate) {
        if (imageBody != null)
            imageBody.setRotate(angle);
    }

    @Override
    public double getAngle() {
        return initAngle + this.getRotate() + imageBody.getRotate();
    }

    @Override
    public Point2D.Double getHotSpot() {
        double angle = imageHead.rotateProperty().get() + this.rotateProperty().get() + initAngle;
        double l = imageHead.getLayoutBounds().getHeight() / 2;
        return new Point2D.Double(
                 this.getLayoutX() + this.getWidth() / 2 -  l * Math.cos(Math.toRadians(angle)),
                 this.getLayoutY() + this.getHeight() / 2 - l * Math.sin(Math.toRadians(angle)));
    }

    @Override
    public double getAngleAtack() {
        return getAngle();
    }

    @Override
    public boolean isRotation() {
        return super.isRotation() || (rotationHead != null && rotationHead.getStatus() != Animation.Status.RUNNING);
    }

    // endregion
}
