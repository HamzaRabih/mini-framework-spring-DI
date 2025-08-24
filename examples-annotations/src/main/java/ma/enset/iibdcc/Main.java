package ma.enset.iibdcc;


import ma.enset.iibdcc.context.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext("ma.enset.iibdcc");

        Controller controller = context.getBean(Controller.class);
        controller.execute();
    }
}