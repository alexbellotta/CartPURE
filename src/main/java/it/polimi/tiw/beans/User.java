package it.polimi.tiw.beans;

/**
 * Class to store user's info.
 * 
 * Email, name, surname, password, address.
 * 
 * @author Alessandro Bellotta
 *
 */
public class User {
	private String email;
	private String name;
	private String surname;
	private String password;
	private String address;
	
	public User(String email, String name, String surname, String address) {
		this.email = email;
		this.name = name;
		this.surname = surname;
		this.address = address;
	}

	public String getEmail() {
		return email;
	}
	
	public String getName() {
		return name;
	}
	
	public String getSurname() {
		return surname;
	}
	
	public String getPassword() {
		return password;
	}
	
	public String getAddress() {
		return address;
	}
}
