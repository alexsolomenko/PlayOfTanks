package scene;

import javafx.scene.image.*;
import javafx.scene.layout.*;

public class ShotView extends ViewObject {
    private ImageView shotImage;

    public ShotView(Pane parent) {
        super(parent);
        Image image = new Image("file:resources/shot.png");
        this.shotImage = new ImageView(image);
        getChildren().add(shotImage);

        if (image != null)
            setPrefSize(image.getWidth(), image.getHeight());
    }

    @Override
    public void setPrefSize(double prefWidth, double prefHeight) {
        super.setPrefSize(prefWidth, prefHeight);

        if (shotImage != null){
            Image image = shotImage.getImage();
            shotImage.setLayoutX((prefWidth - (image != null ? image.getWidth() : 0)) / 2);
            shotImage.setLayoutY((prefHeight - (image != null ? image.getHeight() : 0)) / 2);
        }
    }
}
