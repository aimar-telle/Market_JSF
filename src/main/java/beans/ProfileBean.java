package beans;

import businessLogic.BLFacade;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("profile")
@RequestScoped
public class ProfileBean {

	@Inject private SesionBean sesion;
	BLFacade facadeBL;

	private long reportCount;
	private String oldPassword;
	private String newPassword;
	private String newPassword2;

	public ProfileBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}
	
	@PostConstruct
	public void init() {
		if (sesion.isLogued())
			reportCount = facadeBL.countReportsReceived(sesion.getUser().getEmail());
	}
	
	public String changePassword() {
		FacesContext ctx = FacesContext.getCurrentInstance();
		if (!newPassword.equals(newPassword2)) {
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Pasahitz berriak ez datoz bat", null));
			return null;
		}
		if (!facadeBL.changePassword(sesion.getUser().getEmail(), oldPassword, newPassword)) {
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Pasahitz zaharra okerra da", null));
			return null;
		}
		sesion.getUser().setPassword(newPassword); 
		ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
				"Pasahitza ondo aldatu da", null));
		return null;
	}
	
	public long getReportCount() {
		return reportCount;
	}
	
	public String getName() { 
		return sesion.getUser().getName(); 
	}
	
	public String getEmail() { 
		return sesion.getUser().getEmail(); 
	}

	public String getOldPassword() {
		return oldPassword;
	}

	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getNewPassword2() {
		return newPassword2;
	}

	public void setNewPassword2(String newPassword2) {
		this.newPassword2 = newPassword2;
	}
	
	
	
}