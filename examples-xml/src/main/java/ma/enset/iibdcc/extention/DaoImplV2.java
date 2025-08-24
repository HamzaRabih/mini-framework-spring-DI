package ma.enset.iibdcc.extention;

import ma.enset.iibdcc.dao.DaoImpl;
import ma.enset.iibdcc.dao.IDao;

public class DaoImplV2 implements IDao{
    @Override
    public String getData() {
        return "data V2";

    }
}
