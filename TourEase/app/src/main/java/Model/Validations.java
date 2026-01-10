package Model;

public class Validations {

    public static boolean isEmailValid(String email){
        return email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean isMobileValid(String mob){
        return mob.matches("^(?:\\+94|0)[1-9]\\d{8}$");
    }

    public  static  boolean isPasswordValid(String password){
        return password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
    }
}
