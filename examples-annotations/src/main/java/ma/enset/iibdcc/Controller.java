package ma.enset.iibdcc;

import ma.enset.iibdcc.annotations.Autowired;
import ma.enset.iibdcc.annotations.Component;
import ma.enset.iibdcc.metier.IMetier;

@Component
public class Controller {
    @Autowired
    private IMetier metier;

    public void execute() {
        metier.process();
    }
}