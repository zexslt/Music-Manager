package musicmanager.app.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import musicmanager.app.database.JpaSession;
import musicmanager.app.logging.AuditLog;
import musicmanager.app.models.MusicBand;

import javax.persistence.EntityManager;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class Overview implements Initializable {
    @FXML private Label bandsCountLabel;
    @FXML private Label toursCountLabel;
    @FXML private Label activeToursCountLabel;
    @FXML private VBox topBandsContainer;
    @FXML private Label emptyLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadOverview();
    }

    private void loadOverview() {
        EntityManager manager = null;
        try {
            manager = JpaSession.createEntityManager();
            Long bandCount = manager.createQuery("SELECT COUNT(b) FROM MusicBand b", Long.class)
                    .getSingleResult();
            Long tourCount = manager.createQuery("SELECT COUNT(t) FROM Tour t", Long.class)
                    .getSingleResult();
            List<MusicBand> topBands = manager.createQuery(
                            "SELECT b FROM MusicBand b ORDER BY b.topPosition ASC, b.name ASC", MusicBand.class)
                    .setMaxResults(5)
                    .getResultList();

            bandsCountLabel.setText(Long.toString(bandCount));
            toursCountLabel.setText(Long.toString(tourCount));
            // The current Tour schema has no date or active/inactive field, so each saved tour is counted here.
            activeToursCountLabel.setText(Long.toString(tourCount));
            renderTopBands(topBands);
        } catch (Exception e) {
            AuditLog.failure("Ошибка загрузки обзора", Map.of(), e);
            emptyLabel.setText("Не удалось загрузить данные из базы данных.");
            emptyLabel.setVisible(true);
            emptyLabel.setManaged(true);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка базы данных");
            alert.setHeaderText("Не удалось загрузить обзор");
            alert.setContentText(e.getMessage() == null ? e.toString() : e.getMessage());
            alert.showAndWait();
        } finally {
            if (manager != null && manager.isOpen()) manager.close();
        }
    }

    private void renderTopBands(List<MusicBand> bands) {
        topBandsContainer.getChildren().clear();
        boolean isEmpty = bands.isEmpty();
        emptyLabel.setText("В базе пока нет музыкальных групп.");
        emptyLabel.setVisible(isEmpty);
        emptyLabel.setManaged(isEmpty);

        for (MusicBand band : bands) {
            HBox row = new HBox(14.0);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setMinHeight(62.0);
            row.setStyle("-fx-background-color: #161b2e; -fx-background-radius: 8; -fx-border-color: #232a42; -fx-border-radius: 8;");
            row.setPadding(new javafx.geometry.Insets(10.0, 16.0, 10.0, 16.0));

            VBox rankBadge = new VBox();
            rankBadge.setAlignment(Pos.CENTER);
            rankBadge.setMinSize(38.0, 38.0);
            rankBadge.setPrefSize(38.0, 38.0);
            rankBadge.setStyle("-fx-background-color: #7928ca; -fx-background-radius: 7;");
            Label rank = new Label("#" + band.getTopPosition());
            rank.setTextFill(javafx.scene.paint.Color.WHITE);
            rank.setFont(Font.font("System", javafx.scene.text.FontWeight.BOLD, 13.0));
            rankBadge.getChildren().add(rank);

            Label name = new Label(band.getName());
            name.setTextFill(javafx.scene.paint.Color.WHITE);
            name.setFont(Font.font("System", javafx.scene.text.FontWeight.BOLD, 14.0));
            Pane spacer = new Pane();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            Label chartPosition = new Label("Место в чарте: " + band.getTopPosition());
            chartPosition.setTextFill(javafx.scene.paint.Color.web("#8a99ad"));
            chartPosition.setFont(Font.font("System", 12.0));

            row.getChildren().addAll(rankBadge, name, spacer, chartPosition);
            topBandsContainer.getChildren().add(row);
        }
    }
}
