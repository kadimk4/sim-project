import model.SimShopModel;
import presenter.SimShopPresenter;
import view.SimShopFrame;

public class Main {
    public static void main(String[] args) {
        var model = new SimShopModel();
        var view = new SimShopFrame();
        var presenter = new SimShopPresenter(view, model);
        view.setListener(presenter);
        presenter.start();
        view.setVisible(true);
    }
}
