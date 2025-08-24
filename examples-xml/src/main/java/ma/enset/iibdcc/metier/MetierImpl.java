package ma.enset.iibdcc.metier;

import ma.enset.iibdcc.dao.IDao;

public class MetierImpl implements IMetier {
    private IDao repository;

    public MetierImpl(IDao repository) {
        this.repository = repository;
    }

    @Override
    public void process() {
        System.out.println("Service running with " + repository.getData());
    }
}
