package ma.enset.iibdcc.metier;

import ma.enset.iibdcc.annotations.Autowired;
import ma.enset.iibdcc.annotations.Component;
import ma.enset.iibdcc.dao.IDao;

@Component
public class MetierImpl implements IMetier {
    @Autowired
    private IDao dao;

    @Override
    public void process() {
        System.out.println("Service running with " + dao.getData());
    }
}
