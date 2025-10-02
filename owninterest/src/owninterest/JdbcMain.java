package owninterest;

import java.sql.Connection;
import java.sql.DriverManager;

public class JdbcMain {

	public static void main(String[] args) {
		String url="jdbc:mysql://localhost:3306/demodb";
		String username="root";
		String password="harinibalaji";
		try {
    Class.forName("com.mysql.cj.jdbc.Driver");
    Connection makeconnection=DriverManager.getConnection(url,username,password);
    System.out.println(makeconnection.isClosed());
    //To create statement to establish and execute queries
	}
		catch(Exception e) {
		e.printStackTrace();
	}
	}
}
