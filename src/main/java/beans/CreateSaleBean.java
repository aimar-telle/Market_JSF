package beans;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import jakarta.servlet.http.Part;
import businessLogic.BLFacade;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;


@Named("createSale")
@SessionScoped
public class CreateSaleBean implements Serializable {
	private static final long serialVersionUID = 1L;

	BLFacade facadeBL;

	private String izena;
	private String deskribapena;
	private float prezioa;
	private Date data;
	private String egoera;
	private Part argazkia;

	private List<String> egoerak = new ArrayList<String>(Arrays.asList("Berria","Oso Ona","Egokia","Oso zaharra"));

	private String sellerMail = "";

	@Inject private SesionBean sesion;
	
	public CreateSaleBean() {
		facadeBL = FacadeBean.getBusinessLogic();
		data = new Date();
		System.out.println(egoerak);
	}

	public String sortuEskaintza() {
		try {

			FacesContext ctx = FacesContext.getCurrentInstance();
			
			if (!sesion.isLogued()) {
				ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Saioa hasi behar duzu eskaintza bat sortzeko", null));
				return null;
			}
			
			String sellerMail = sesion.getUser().getEmail();
			
			File img = null;
			if (argazkia != null && argazkia.getSize() > 0) {
				img = File.createTempFile("argazkia_", "_" + argazkia.getSubmittedFileName());
				try (InputStream in = argazkia.getInputStream()) {
					Files.copy(in, img.toPath(), StandardCopyOption.REPLACE_EXISTING);
				}
			}

			int numEgoera = egoerak.indexOf(egoera);

			facadeBL.createSale(
					izena,
					deskribapena,
					numEgoera,
					prezioa,
					data,
					sellerMail,
					img
					);

			garbitu();
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,"Eskaintza ondo sortu da", null));
			ctx.getExternalContext().getFlash().setKeepMessages(true);
			return "hasiera";

		} catch (ParamNullException | MustBeLaterThanTodayException |
				SaleAlreadyExistException e) {
			e.printStackTrace();
			return null;
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

	public String getIzenburua() { return izena; }
	public void setIzenburua(String izena) { this.izena = izena; }

	public String getDeskribapena() { return deskribapena; }
	public void setDeskribapena(String deskribapena) { this.deskribapena = deskribapena; }

	public float getPrezioa() { return prezioa; }
	public void setPrezioa(float prezioa) { this.prezioa = prezioa; }

	public Date getData() { return data; }
	public void setData(Date data) { this.data = data; }

	public String getEgoera() { return egoera; }
	public void setEgoera(String egoera) { this.egoera = egoera; }

	public Part getArgazkia() { return argazkia; }
	public void setArgazkia(Part argazkia) { this.argazkia = argazkia; }

	public List<String> getEgoerak() {
		return egoerak;
	}
	public String getSellerMail() { return sellerMail; }
	public void setSellerMail(String sellerMail) { this.sellerMail = sellerMail; }

	private void garbitu() {
		izena = null;
		deskribapena = null;
		prezioa = 0;
		data = new Date();
		egoera = null;
		argazkia = null;
	}

	public String itxi() {
		garbitu();
		return "Hasiera";
	}

	public void validateData(jakarta.faces.context.FacesContext ctx, jakarta.faces.component.UIComponent comp,
			Object value) throws jakarta.faces.validator.ValidatorException {
		Date d = (Date) value;
		if (d == null || d.before(configuration.UtilDate.trim(new Date()))) {
			throw new jakarta.faces.validator.ValidatorException(
					new jakarta.faces.application.FacesMessage(
							jakarta.faces.application.FacesMessage.SEVERITY_ERROR,
							"Data gaurkoa edo geroagokoa izan behar da", null));
		}
	}


}