package beans;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import businessLogic.BLFacade;
import domain.Sale;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("mySales")
@SessionScoped
public class MySalesBean implements Serializable {
	private static final long serialVersionUID = 1L;

	BLFacade facadeBL;

	@Inject private SesionBean sesion;
	@Inject private QuerySalesBean querySales;

	private String searchText = "";
	private List<Sale> sales = new ArrayList<Sale>();
	private boolean searched = false;

	public MySalesBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}

	public void search() {
		sales = facadeBL.getMySales(searchText, sesion.getUser().getEmail());
		searched = true;
	}

	public String getSearchText() { return searchText; }
	public void setSearchText(String searchText) { this.searchText = searchText; }

	public List<Sale> getSales() { return sales; }

	public boolean isSearched() { return searched; }

	public String ikusi(Sale sale) {
		String helb = querySales.ikusi(sale);
		querySales.setAtzera("MySales?faces-redirect=true");
		return helb;
	}
}