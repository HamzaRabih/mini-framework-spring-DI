    package ma.enset.iibdcc.dao;

    import ma.enset.iibdcc.annotations.Component;

    @Component
    public class DaoImpl implements IDao {
        @Override
        public String getData() {
            return "Repository data (annotation)";
        }
    }