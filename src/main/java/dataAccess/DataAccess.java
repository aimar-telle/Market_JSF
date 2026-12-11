package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import configuration.UtilDate;
import domain.Seller;
import domain.Sale;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.ReportAlreadyExistException;
import exceptions.SaleAlreadyExistException;
import util.JPAUtil;

/**
 * It implements the data access to the objectDb database
 */
public class DataAccess  {

	private static final int baseSize = 160;
	private static final String basePath="src/main/resources/images/";


	public DataAccess()  {
		initializeDB();
	}

	/**
	 * This method  initializes the database with some products and sellers.
	 * This method is invoked by the business logic (constructor of BLFacadeImplementation) when the option "initialize" is declared in the tag dataBaseOpenMode of resources/config.xml file
	 */	
	public void initializeDB(){

		EntityManager em = JPAUtil.getEntityManager();

		try { 
			em.getTransaction().begin();

			//Hutsik ez badago atera
			long n = em.createQuery("SELECT COUNT(s) FROM Seller s", Long.class).getSingleResult();
			if (n > 0) {
				em.getTransaction().commit();
				return;
			}



			//Create sellers 
			Seller seller1=new Seller("seller1@gmail.com","Aitor Fernandez");
			Seller seller2=new Seller("seller22@gmail.com","Ane Gaztañaga");
			Seller seller3=new Seller("seller3@gmail.com","Test Seller");
			
			seller1.setPassword("123");
			seller2.setPassword("123");
			seller3.setPassword("123");
			

			//Create products
			Date today = UtilDate.trim(new Date());


			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 2, 10,  today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi",2 ,  20,  today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 1, 175,  today, null);


			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200,today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3,225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3,45, today, null);


			em.persist(seller1);
			em.persist(seller2);
			em.persist(seller3);


			em.getTransaction().commit();
			System.out.println("Db initialized");
		}
		catch (Exception e){
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			e.printStackTrace();
		} finally {
			em.close();
		}
	}


	/**
	 * This method creates/adds a product to a seller
	 * 
	 * @param title of the product
	 * @param description of the product
	 * @param status 
	 * @param selling price
	 * @param category of a product
	 * @param publicationDate
	 * @return Product
	 * @throws SaleAlreadyExistException if the same product already exists for the seller
	 * @throws ParamNullException 
	 */
	public Sale createSale(String title, String description, int status, float price,  Date pubDate, String sellerEmail, File file) throws  ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException, ParamNullException {

		System.out.println(">> DataAccess: createSale=> title= "+title+" seller="+sellerEmail);
		if (title==null || description==null || pubDate==null || sellerEmail==null)
			throw new ParamNullException("DataAccess.ParamNullException");
		if(pubDate.before(UtilDate.trim(new Date()))) 
			throw new MustBeLaterThanTodayException("ErrorSaleMustBeLaterThanToday");

		EntityManager em = JPAUtil.getEntityManager();

		try {

			em.getTransaction().begin();

			Seller seller = em.find(Seller.class, sellerEmail);

			if (seller.doesSaleExists( title)) {
				em.getTransaction().rollback();
				throw new SaleAlreadyExistException("SaleAlredyExists");
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);
			em.persist(sale);

			em.getTransaction().commit();
			System.out.println("sale stored "+sale+ " "+seller);
			return sale;

		} catch (NullPointerException e) {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw e;
		} finally{
			em.close();
		}
	}

	/**
	 * This method retrieves all the products that contain a desc text in a title
	 * 
	 * @param desc the text to search
	 * @return collection of products that contain desc in a title
	 */
	public List<Sale> getSales(String desc) {
		System.out.println(">> DataAccess: getProducts=> from= "+desc);

		EntityManager em = JPAUtil.getEntityManager();
		try {

			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1",Sale.class);   
			query.setParameter(1, "%"+desc+"%");

			return query.getResultList();

		} finally{
			em.close();
		}

	}

	/**
	 * This method retrieves the products that contain a desc text in a title and the publicationDate today or before
	 * 
	 * @param desc the text to search
	 * @return collection of products that contain desc in a title
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate, String email) {
		System.out.println(">> DataAccess: getPublishedSales=> desc= " + desc);

		EntityManager em = JPAUtil.getEntityManager();

		try {

			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <= ?2 AND s.seller.email <> ?3", Sale.class);
			query.setParameter(1, "%" + desc + "%");
			query.setParameter(2, pubDate);
			query.setParameter(3, email);

			return query.getResultList();

		} finally {
			em.close();
		}
	}
	
	public List<Sale> getMySales(String desc, String email) {
		System.out.println(">> DataAccess: getPublishedSales=> desc= " + desc);

		EntityManager em = JPAUtil.getEntityManager();

		try {

			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.seller.email = ?2", Sale.class);

			query.setParameter(1, "%" + desc + "%");
			query.setParameter(2, email);

			return query.getResultList();

		} finally {
			em.close();
		}
	}
	
	public List<Sale> getSalesEgoera(String desc, Date pubDate, String email, String egoera){
		System.out.println(">> DataAccess: getPublishedSales=> desc= " + desc);

		EntityManager em = JPAUtil.getEntityManager();

		List<String> egoerak = new ArrayList<String>(Arrays.asList("Berria","Oso Ona","Egokia","Oso zaharra"));

		
		int numEgoera = egoerak.indexOf(egoera);
		
		try {

			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <= ?2 AND s.seller.email <> ?3 AND s.status = ?4", Sale.class);
			query.setParameter(1, "%" + desc + "%");
			query.setParameter(2, pubDate);
			query.setParameter(3, email);
			query.setParameter(4, numEgoera);

			return query.getResultList();

		} finally {
			em.close();
		}
	}


	public BufferedImage getFile(String fileName) {
		File file=new File(basePath+fileName);
		BufferedImage targetImg=null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException ex) {
			ex.printStackTrace();
		}
		return targetImg;

	}

	public BufferedImage rescale(BufferedImage originalImage)
	{
		System.out.println("rescale "+originalImage);
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}


	public Seller login(String mail, String pass) {

		EntityManager em = JPAUtil.getEntityManager();

		TypedQuery<Seller> query = em.createQuery(
				"SELECT u FROM Seller u WHERE u.email = ?1 AND u.password = ?2",
				Seller.class
				);
		query.setParameter(1, mail);
		query.setParameter(2, pass);
		
		return query.getResultList().isEmpty() ? null : query.getResultList().get(0);
	}
	
	public Seller register(String mail, String pass, String name) {
		
		EntityManager em = JPAUtil.getEntityManager();
		Seller s = null;
		
		TypedQuery<Seller> query = em.createQuery("SELECT s FROM Seller s WHERE s.email = ?1", Seller.class);
		query.setParameter(1, mail);
		
		if(!query.getResultList().isEmpty()) {
			FacesContext.getCurrentInstance().addMessage(null,
	                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Mail honek badu kontu bat, egin login mesedez", null));
	            return null;
		}
		try {
			em.getTransaction().begin();
			
			s = new Seller(mail,name);
			s.setPassword(pass);
			em.persist(s);
			
			em.getTransaction().commit();
		}catch (Exception e){
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			e.printStackTrace();
			s = null;
		} finally {
			em.close();
		}
		return s;

	}

	
	public void reportSale(Integer saleNumber, String reporterEmail, String reason)
			throws ReportAlreadyExistException {

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Sale sale = em.find(Sale.class, saleNumber);
			Seller reporter = em.find(Seller.class, reporterEmail);

			if (sale.isReportedBy(reporterEmail)) {
				em.getTransaction().rollback();
				throw new ReportAlreadyExistException("Dagoeneko salatu duzu eskaintza hau");
			}

			sale.addReport(reason, new Date(), reporter);

			em.getTransaction().commit();
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw e;
		} finally {
			em.close();
		}
	}
	
	public int countReports(int saleNumber) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			Sale sale = em.find(Sale.class, saleNumber);
			return sale.getReports().size();
		} finally {
			em.close();
		}
	}
	
	public long countReportsReceived(String email) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			return em.createQuery(
					"SELECT COUNT(r) FROM Report r WHERE r.sale.seller.email = ?1", Long.class)
					.setParameter(1, email).getSingleResult();
		} finally {
			em.close();
		}
	}

	public boolean changePassword(String email, String oldPassword, String newPassword) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Seller seller = em.find(Seller.class, email);
			if (seller == null || !seller.getPassword().equals(oldPassword)) {
				em.getTransaction().rollback();
				return false;
			}
			seller.setPassword(newPassword);
			em.getTransaction().commit();
			return true;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw e;
		} finally {
			em.close();
		}
	}



}
