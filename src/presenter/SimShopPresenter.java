package presenter;

import model.SimShopModel;
import view.SimShopListener;
import view.SimShopView;

public class SimShopPresenter implements SimShopListener {

    private final SimShopView view;
    private final SimShopModel model;

    public SimShopPresenter(SimShopView view, SimShopModel model) {
        this.view = view;
        this.model = model;
    }

    public void start() {
        refreshAll();
    }

    @Override
    public void onAdd() {
        var values = view.formValues();
        var error = model.tryAdd(
                values[0],
                values[1],
                values[2],
                values[3],
                values[4],
                values[5],
                view.formTariff()
        );
        if (error != null) {
            view.showError(error);
            return;
        }
        view.clearError();
        view.clearForm();
        refreshAll();
    }

    @Override
    public void onFilterChanged() {
        refreshAll();
    }

    @Override
    public void onPeriodChanged() {
        refreshAll();
    }

    @Override
    public void onStatTariffChanged() {
        refreshAll();
    }

    private void refreshAll() {
        var list = model.filtered(view.filterTariff(), view.filterName());
        view.showTable(list);
        view.showStatus(list.size(), model.totalCount(), model.revenue(list), model.average(list));
        view.showPeriodCount(model.countPeriod(list, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(list, view.statTariff()));
        view.showTop3(model.top3(list));
        view.showUnique(model.uniqueClients(list));
    }
}
