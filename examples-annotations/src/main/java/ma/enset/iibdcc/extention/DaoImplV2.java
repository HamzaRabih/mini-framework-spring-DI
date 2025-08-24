package ma.enset.iibdcc.extention;

import ma.enset.iibdcc.dao.IDao;
import ma.enset.iibdcc.annotations.Component;

@Component
public class DaoImplV2 implements IDao{
    @Override
    public String getData() {
        return "data V2";

    }
}
