public class Booking {
    private User customer; 
    private int day;
    private int court;
    private int hour;

    public Booking(User customer, int day, int court, int hour){
        this.customer = customer;
        this.day = day;
        this.court = court;
        this.hour = hour;
    }
    
    public User getCustomer() { return customer; }
    public int getDay() { return day; }
    public int getCourt() {return court; }
    public int getHour() { return hour; }

    public boolean sameSlot(int day, int court, int hour){ 
        return this.day == day && this.court == court && this.hour == hour;
    }
}
