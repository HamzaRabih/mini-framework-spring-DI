package ma.enset.iibdcc;

import ma.enset.iibdcc.metier.IMetier;

public class Controller {
    private IMetier service;

    public void setService(IMetier service) {
        this.service = service;
    }

    public void execute() {
        service.process();
    }
}