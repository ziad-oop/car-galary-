package car_galary.com.models;

public class Service {
    private int service_id;
    private String name;
    private double price;

    public Service(int service_id, String name, double price){
        this.service_id=service_id;
        this.name = name;
        this.price = price;
    }

    @Override
    public String toString(){
        return "Service{name='" + name + "', price=" + price + "}";
    }

    public Object getServiceId() {
        throw new UnsupportedOperationException("Not supported yet."); 
    }

    public Object getName() {
        throw new UnsupportedOperationException("Not supported yet."); 
    }

    public Object getPrice() {
        throw new UnsupportedOperationException("Not supported yet."); 
    }
}
