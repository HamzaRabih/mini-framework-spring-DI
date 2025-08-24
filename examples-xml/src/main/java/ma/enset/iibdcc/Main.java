package ma.enset.iibdcc;


import ma.enset.iibdcc.context.ClassPathXmlApplicationContext;

public class Main {
    public static void main(String[] args) {

        ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("beans.xml");

        Controller controller = (Controller) context.getBean("controller");
        controller.execute();
    }
}