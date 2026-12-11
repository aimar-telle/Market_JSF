package businessLogic;
import java.io.File;
import java.util.Date;
import java.util.List;


import dataAccess.DataAccess;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.ReportAlreadyExistException;
import exceptions.SaleAlreadyExistException;

import java.awt.image.BufferedImage;
import java.awt.Image;
import javax.imageio.ImageIO;
import java.io.IOException;


/**
 * It implements the business logic as a web service.
 */
public class BLFacadeImplementation  implements BLFacade {
	private static final int baseSize = 160;

	private static final String basePath="src/main/resources/images/";
	DataAccess dbManager;

	public BLFacadeImplementation()  {		
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager=new DataAccess();		
	}

	public BLFacadeImplementation(DataAccess da)  {
		System.out.println("Creating BLFacadeImplementation instance with DataAccess parameter");
		dbManager=da;		
	}


	/**
	 * {@inheritDoc}
	 */
	public Sale createSale(String title, String description,int status, float price, Date pubDate, String sellerEmail, File file) throws  ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		Sale product=dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);		
		return product;
	};

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getSales(String desc){
		List<Sale>  rides=dbManager.getSales(desc);
		return rides;
	}

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate, String email) {
		List<Sale>  rides=dbManager.getPublishedSales(desc,pubDate,email);
		return rides;
	}
	
	public List<Sale> getMySales(String desc, String email){
		List<Sale>  rides=dbManager.getMySales(desc,email);
		return rides;
	}
	
	public List<Sale> getSalesEgoera(String desc, Date pubDate, String email, String egoera) {
		List<Sale>  rides=dbManager.getSalesEgoera(desc,pubDate,email,egoera);
		return rides;
	}
	
	/**
	 * {@inheritDoc}
	 */
	public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}


	/**
	 * {@inheritDoc}
	 */

	public void initializeBD(){
		dbManager.initializeDB();
	}
	/**
	 * {@inheritDoc}
	 */
	public Image downloadImage(String imageName) {
		File image = new File(basePath+imageName);
		try {
			return ImageIO.read(image);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public Seller login(String mail, String pass) {
		return dbManager.login(mail,pass);
	}

	public Seller register(String mail, String pass, String name) {
		return dbManager.register(mail,pass,name);
	}

	public void reportSale(Integer saleNumber, String reporterEmail, String reason) throws ReportAlreadyExistException{
		dbManager.reportSale(saleNumber, reporterEmail, reason);
	}

	public int countReports(int saleNumber) {
		return dbManager.countReports(saleNumber);
	}
	
	public long countReportsReceived(String email) {
		return dbManager.countReportsReceived(email);
	}
	
	public boolean changePassword(String email, String oldPassword, String newPassword) {
		return dbManager.changePassword(email, oldPassword, newPassword);
	}
	

}

