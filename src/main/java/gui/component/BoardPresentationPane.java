package gui.component;
import gui.theme.UiStyles;
import gui.theme.UiTheme;
import javafx.geometry.Pos;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
/** Owns CP roof artwork while BoardGridPane continues to own the 81 cells. */
public class BoardPresentationPane extends VBox {
    private final BoardGridPane board;
    private final ImageView roof = UiStyles.image("roof", 680, 127.282);
    public BoardPresentationPane(BoardGridPane board) {
        this.board = board; setAlignment(Pos.TOP_CENTER);
        getChildren().addAll(roof, board); setUiTheme(UiTheme.NORMAL);
    }
    public void setUiTheme(UiTheme theme) {
        boolean cp = theme == UiTheme.CP;
        roof.setVisible(cp); roof.setManaged(cp);
        double side = cp ? 648.615 : 675;
        board.setMinSize(side, side); board.setPrefSize(side, side); board.setMaxSize(side, side);
        setMinWidth(cp ? 680 : 675); setPrefWidth(cp ? 680 : 675);
    }
}
