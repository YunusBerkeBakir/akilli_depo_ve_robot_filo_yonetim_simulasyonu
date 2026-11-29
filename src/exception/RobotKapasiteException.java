package exception;

public class RobotKapasiteException extends RuntimeException{
    private final String robot_id;
    private final double hatali_deger;

    public RobotKapasiteException(String mesaj){
        super(mesaj);
        this.robot_id = "GENEL";
        this.hatali_deger = -1.0;
    }

    public RobotKapasiteException(String robot_id, double hatali_deger, String detay){
        super("Robot kapasite/sınır hatası [" + robot_id + "]: " + detay + " (Değer: " + hatali_deger + ")");
        this.robot_id = robot_id;
        this.hatali_deger = hatali_deger;
    }

    public String getRobot_id(){
        return robot_id;
    }

    public double getHatali_deger(){
        return hatali_deger;
    }
}
