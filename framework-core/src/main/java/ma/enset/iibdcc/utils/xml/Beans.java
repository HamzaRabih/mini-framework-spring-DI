package ma.enset.iibdcc.utils.xml;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.List;

/**
 * Classes JAXB pour représenter la structure XML.
 */
@XmlRootElement(name = "beans")
public class Beans {
    private List<Bean> beans;

    @XmlElement(name = "bean")
    public List<Bean> getBeans() {
        return beans;
    }

    public void setBeans(List<Bean> beans) {
        this.beans = beans;
    }
}