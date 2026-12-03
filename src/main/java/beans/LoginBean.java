package beans;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("login")
@RequestScoped
public class LoginBean {
	@Inject private SesionBean sesion;
	private String email;
	private String password;
	
	
	BLFacade facadeBL;

	public LoginBean() {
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


	public String login() {
        Seller s = facadeBL.login(email, password);
        if (s == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email ala pasahitza okerra", null));
            return null;
        }
        sesion.setUser(s);
        return "zuzena";
    }
}
	