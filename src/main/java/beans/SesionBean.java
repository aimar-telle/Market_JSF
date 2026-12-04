package beans;

import java.io.Serializable;

import domain.Seller;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("sesion")
@SessionScoped
public class SesionBean implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private Seller usr;  

    public boolean isLogued() { return usr != null; }

    public Seller getUser() { return usr; }
    public void setUser(Seller usr) { this.usr = usr; }

    public String logout() {
        usr = null;
        FacesContext ctx = FacesContext.getCurrentInstance();
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Saioa ondo itxi da", null));
        ctx.getExternalContext().getFlash().setKeepMessages(true);
        ctx.getExternalContext().invalidateSession();
        return "hasiera?faces-redirect=true";
    }
}