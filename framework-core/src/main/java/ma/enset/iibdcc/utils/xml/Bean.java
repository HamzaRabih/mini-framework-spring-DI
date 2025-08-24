package ma.enset.iibdcc.utils.xml;


import org.glassfish.jaxb.runtime.v2.runtime.property.Property;
import jakarta.xml.bind.annotation.*;

import java.util.List;

/**
 * Classes JAXB pour représenter la structure XML.
 */

public class Bean {
    private String id;
    private String className;
    private List<ConstructorArg> constructorArgs;
    private List<BeanProperty> properties;

    @XmlAttribute(name = "id")
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @XmlAttribute(name = "class")
    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    @XmlElement(name = "constructor-arg")
    public List<ConstructorArg> getConstructorArgs() {
        return constructorArgs;
    }

    public void setConstructorArgs(List<ConstructorArg> constructorArgs) {
        this.constructorArgs = constructorArgs;
    }

    @XmlElement(name = "property")
    public List<BeanProperty> getProperties() {
        return properties;
    }

    public void setProperties(List<BeanProperty> properties) {
        this.properties = properties;
    }
}
