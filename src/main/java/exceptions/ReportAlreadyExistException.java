package exceptions;

public class ReportAlreadyExistException extends Exception {

	private static final long serialVersionUID = 1L;
	public ReportAlreadyExistException()
	{
		super();
	}
	/**This exception is triggered if the date of the product to sell is previous than today
	 *@param s String of the exception
	 */
	public ReportAlreadyExistException(String s)
	{
		super(s);
	}
}
