package beans;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import businessLogic.BLFacade;
import configuration.UtilDate;
import domain.Sale;
import domain.Seller;
import exceptions.ReportAlreadyExistException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("querySales")
@SessionScoped
public class QuerySalesBean implements Serializable{
	private static final long serialVersionUID = 1L;

	BLFacade facadeBL;

	@Inject private SesionBean sesion;
	private String searchText = "";
	private List<Sale> sales = new ArrayList<Sale>();
	private Sale selected;
	private boolean searched = false;
	private String irudia;
	private List<String> egoerak = new ArrayList<String>(Arrays.asList("Berria","Oso Ona","Egokia","Oso zaharra"));
	
	private String bilEgoera = "";
	
	private String reportReason;
	private int reportCount;
	
	
	private String atzera = "QuerySales?faces-redirect=true";

	

	public QuerySalesBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}


	public void search() {
		Date today = UtilDate.trim(new Date());
		
		Seller currentseller = sesion.getUser();
		String useremail = "";
		if (currentseller != null) {
			useremail = currentseller.getEmail();
		}
		
		sales = facadeBL.getPublishedSales(searchText, today, useremail);
		searched = true;
		this.atzera="QuerySales?faces-redirect=true";
	}
	
	public void searchByEgoera() {
		Date today = UtilDate.trim(new Date());
		
		Seller currentseller = sesion.getUser();
		String useremail = "";
		if (currentseller != null) {
			useremail = currentseller.getEmail();
		}
		
		sales = facadeBL.getSalesEgoera(searchText, today, useremail, bilEgoera);
		searched = true;
		this.atzera="EskaintzakBilatuEgoera?faces-redirect=true";

	}

	public String getSearchText() { return searchText; }
	public void setSearchText(String searchText) { this.searchText = searchText; }

	public List<Sale> getSales() { return sales; }

	public boolean isSearched() { return searched; }

	public void setSelected(Sale sale) {
		this.selected = sale;
	}

	public Sale getSelected() {
		return this.selected;
	}
	

	public String getReportReason() {
		return reportReason;
	}


	public void setReportReason(String reportReason) {
		this.reportReason = reportReason;
	}


	public int getReportCount() {
		return reportCount;
	}


	public void setReportCount(int reportCount) {
		this.reportCount = reportCount;
	}


	public String getIrudia() { return irudia; }
	
	public String getAtzera() { return atzera; }
	
	public String joanAtzera() { return atzera; }
	
	public void setAtzera(String atzera) { this.atzera = atzera; }

	
	
	public List<String> getEgoerak() {
		return egoerak;
	}


	public void setEgoerak(List<String> egoerak) {
		this.egoerak = egoerak;
	}
	
	


	public String getBilEgoera() {
		return bilEgoera;
	}


	public void setBilEgoera(String bilEgoera) {
		this.bilEgoera = bilEgoera;
	}


	public String getSelectedEgoera() {
		if (selected == null) return "";
		int status = selected.getStatus();
		if (status < 0 || status >= egoerak.size()) return "";
		return egoerak.get(status);
	}

	public String ikusi(Sale sale) {
		this.selected=sale;
		this.irudia=kargatuIrudia(sale);
		reportCount = facadeBL.countReports(sale.getSaleNumber());
		System.out.println(sale.getFile());
		return "ShowSale?faces-redirect=true";
	}

	private String kargatuIrudia(Sale s) {
		try {
			String file = s.getFile();
			System.out.println("kargatuIrudia: file = " + file);
			if (file == null || file.isEmpty()) return null;

			Image img = facadeBL.downloadImage(file);
			System.out.println("kargatuIrudia: img = " + img);
			if (img == null) return null;

			BufferedImage bimg = (BufferedImage) img;
			System.out.println("kargatuIrudia: " + bimg.getWidth() + "x" + bimg.getHeight()
			+ " tipo=" + bimg.getType());

			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(bimg, "png", baos);
			boolean ok = ImageIO.write(bimg, "png", baos);
			System.out.println("kargatuIrudia: write=" + ok + " bytes=" + baos.size());

			return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
	
	public String report() {
		FacesContext ctx = FacesContext.getCurrentInstance();

		if (!sesion.isLogued()) {
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Saioa hasi behar duzu salatzeko", null));
			return null;
		}
		try {
			facadeBL.reportSale(selected.getSaleNumber(), sesion.getUser().getEmail(), reportReason);
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
					"Salaketa bidali da", null));
		} catch (ReportAlreadyExistException e) {
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					e.getMessage(), null));
		}finally {
			reportReason = null;
		}
		reportCount = facadeBL.countReports(selected.getSaleNumber());
		return null;
	}
	

}

