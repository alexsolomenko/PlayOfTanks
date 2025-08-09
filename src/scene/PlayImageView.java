package scene;

import javafx.scene.image.*;
import javafx.scene.layout.Pane;

public class PlayImageView extends ViewObject {
    private ImageView explImage;

    public PlayImageView(Pane parent, String imageUrl) {
        super(parent);
        Image image = new Image(imageUrl);
        this.explImage = new ImageView(image);
        getChildren().add(explImage);

        if (image != null)
            setPrefSize(image.getWidth(), image.getHeight());
    }
}
