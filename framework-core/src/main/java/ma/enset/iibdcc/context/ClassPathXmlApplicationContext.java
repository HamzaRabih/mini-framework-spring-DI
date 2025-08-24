package ma.enset.iibdcc.context;

import jakarta.xml.bind.*;
import ma.enset.iibdcc.utils.xml.Bean;
import ma.enset.iibdcc.utils.xml.BeanProperty;
import ma.enset.iibdcc.utils.xml.Beans;
import ma.enset.iibdcc.utils.xml.ConstructorArg;


import java.io.File;
import java.io.InputStream;
import java.lang.reflect.*;
import java.util.*;

public class ClassPathXmlApplicationContext {
    private Map<String, Object> beans = new HashMap<>();
    private Map<String, Bean> beanDefinitions = new HashMap<>();

    public ClassPathXmlApplicationContext(String xmlPath) {
        try {
            // Lire XML via JAXB
            JAXBContext context = JAXBContext.newInstance(Beans.class, Bean.class, ConstructorArg.class, BeanProperty.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            InputStream is = getClass().getClassLoader().getResourceAsStream(xmlPath);
            if (is == null) {
                throw new IllegalArgumentException("Fichier XML non trouvé : " + xmlPath);
            }
            Beans beansConfig = (Beans) unmarshaller.unmarshal(is);

            // 1. Stocker les définitions
            for (Bean beanConfig : beansConfig.getBeans()) {
                beanDefinitions.put(beanConfig.getId(), beanConfig);
            }

            // 2. Créer toutes les instances (constructeurs simples ou vides)
            for (Bean beanConfig : beansConfig.getBeans()) {
                Object instance = createInstance(beanConfig);
                beans.put(beanConfig.getId(), instance);
            }

            // 3. Injection setter ou field
            for (Bean beanConfig : beansConfig.getBeans()) {
                Object instance = beans.get(beanConfig.getId());
                injectDependencies(instance, beanConfig);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Object createInstance(Bean beanConfig) throws Exception {
        Class<?> clazz = Class.forName(beanConfig.getClassName());

        // S’il y a des constructor-arg
        if (beanConfig.getConstructorArgs() != null && !beanConfig.getConstructorArgs().isEmpty()) {
            List<Object> args = new ArrayList<>();
            List<Class<?>> paramTypes = new ArrayList<>();

            for (ConstructorArg arg : beanConfig.getConstructorArgs()) {
                Bean dependencyDef = beanDefinitions.get(arg.getRef());
                Class<?> depClass = Class.forName(dependencyDef.getClassName());

                Object dependency = beans.get(arg.getRef());
                if (dependency == null) {
                    dependency = createInstance(dependencyDef); // création récursive
                    beans.put(arg.getRef(), dependency);
                }

                args.add(dependency);
                paramTypes.add(depClass.getInterfaces().length > 0
                        ? depClass.getInterfaces()[0] // inject via interface si dispo
                        : depClass);
            }

            Constructor<?> constructor = clazz.getConstructor(paramTypes.toArray(new Class[0]));
            return constructor.newInstance(args.toArray());
        }

        // Sinon constructeur par défaut
        return clazz.getDeclaredConstructor().newInstance();
    }

    private void injectDependencies(Object instance, Bean beanConfig) throws Exception {
        if (beanConfig.getProperties() != null) {
            for (BeanProperty prop : beanConfig.getProperties()) {
                Object dependency = beans.get(prop.getRef());

                String setterName = "set" + prop.getName().substring(0, 1).toUpperCase()
                        + prop.getName().substring(1);

                try {
                    Method setter = instance.getClass().getMethod(
                            setterName,
                            dependency.getClass().getInterfaces().length > 0
                                    ? dependency.getClass().getInterfaces()[0]
                                    : dependency.getClass()
                    );
                    setter.invoke(instance, dependency);
                } catch (NoSuchMethodException e) {
                    // fallback : injection par champ
                    Field field = instance.getClass().getDeclaredField(prop.getName());
                    field.setAccessible(true);
                    field.set(instance, dependency);
                }
            }
        }
    }

    public Object getBean(String id) {
        return beans.get(id);
    }

    public <T> T getBean(Class<T> clazz) {
        for (Object bean : beans.values()) {
            if (clazz.isAssignableFrom(bean.getClass())) {
                return clazz.cast(bean);
            }
        }
        return null;
    }
}
