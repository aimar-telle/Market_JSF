package domain;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Report {
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer reportId;
		
	private String reason;
	private Date date;
	
	@ManyToOne
	private Seller reporter;
	
	@ManyToOne
	private Sale sale;
	
	public Report() {
		super();
	}
	
	public Report(String reason, Date date, Seller reporter, Sale sale) {
		this.reason = reason;
		this.date = date;
		this.reporter = reporter;
		this.sale = sale;
	}

	public Integer getReportId() {
		return reportId;
	}

	public void setReportId(Integer reportId) {
		this.reportId = reportId;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public Seller getReporter() {
		return reporter;
	}

	public void setReporter(Seller reporter) {
		this.reporter = reporter;
	}

	public Sale getSale() {
		return sale;
	}

	public void setSale(Sale sale) {
		this.sale = sale;
	}
	
}
