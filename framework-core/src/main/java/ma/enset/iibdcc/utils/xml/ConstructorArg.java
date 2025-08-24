package ma.enset.iibdcc.utils.xml;

import jakarta.xml.bind.annotation.*;

public class ConstructorArg {
    private String ref;

    @XmlAttribute(name = "ref")
    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }
}

