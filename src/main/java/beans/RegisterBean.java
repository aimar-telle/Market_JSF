package beans;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("register")
@RequestScoped
public class RegisterBean {
	
	private String email;
	private String password;
	private String password2;
	private String name;
	
	BLFacade facadeBL;
	
	public RegisterBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPassword2() {
		return password2;
	}

	public void setPassword2(String password2) {
		this.password2 = password2;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public String register() {
		if (!password.equals(password2)) {
			FacesContext.getCurrentInstance().addMessage(null,
	                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Pasahitzak ezberdinak dira", null));
	            return null;
		}
		
		Seller s = facadeBL.register(email, password, name);
		
		if (s == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ezin da erabiltzailea sortu", null));
            return null;
        }
		
		FacesContext ctx = FacesContext.getCurrentInstance();
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Erabiltzailea ondo sortu da, egin login mesedez", null));
        ctx.getExternalContext().getFlash().setKeepMessages(true);
		
		return "hasiera";
	}

}
