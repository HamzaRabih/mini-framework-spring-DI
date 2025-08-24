package ma.enset.iibdcc.context;



import ma.enset.iibdcc.annotations.Autowired;
import ma.enset.iibdcc.annotations.Component;
import org.reflections.Reflections;

import java.lang.reflect.*;
import java.util.*;

public class AnnotationConfigApplicationContext {
    private Map<String, Object> beans = new HashMap<>();

    public AnnotationConfigApplicationContext(String basePackage) {
        try {
            // Scanner le package pour toutes les classes annotées @Component
            Reflections reflections = new Reflections(basePackage);
            Set<Class<?>> componentClasses = reflections.getTypesAnnotatedWith(Component.class);

            // 1. Instancier tous les beans (constructeur par défaut ou constructeur @Autowired)
            for (Class<?> clazz : componentClasses) {
                createBean(clazz);
            }

            // 2. Injection par champ et setter
            for (Object bean : beans.values()) {
                injectDependencies(bean);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Object createBean(Class<?> clazz) throws Exception {
        // 🔹 Si c'est une interface, chercher une implémentation
        if (clazz.isInterface()) {
            for (Object bean : beans.values()) {
                if (clazz.isAssignableFrom(bean.getClass())) {
                    return bean;
                }
            }
            // Scanner toutes les classes annotées @Component qui implémentent cette interface
            Reflections reflections = new Reflections("ma.enset.iibdcc");
            Set<Class<?>> impls = reflections.getSubTypesOf((Class<Object>) clazz);
            for (Class<?> implClass : impls) {
                if (implClass.isAnnotationPresent(Component.class)) {
                    return createBean(implClass);
                }
            }
            throw new RuntimeException("Aucune implémentation trouvée pour " + clazz.getName());
        }

        if (beans.containsKey(clazz.getName())) {
            return beans.get(clazz.getName());
        }

        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        Constructor<?> autowiredConstructor = null;
        for (Constructor<?> c : constructors) {
            if (c.isAnnotationPresent(Autowired.class)) {
                autowiredConstructor = c;
                break;
            }
        }

        Object instance;
        if (autowiredConstructor != null) {
            Class<?>[] paramTypes = autowiredConstructor.getParameterTypes();
            Object[] args = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; i++) {
                args[i] = createBean(paramTypes[i]);
            }
            instance = autowiredConstructor.newInstance(args);
        } else {
            instance = clazz.getDeclaredConstructor().newInstance();
        }

        beans.put(clazz.getName(), instance);
        return instance;
    }

    private void injectDependencies(Object bean) throws Exception {
        Class<?> clazz = bean.getClass();

        // Injection champs
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Autowired.class)) {
                Object dependency = beans.get(field.getType().getName());
                if (dependency == null) {
                    dependency = createBean(field.getType());
                }
                field.setAccessible(true);
                field.set(bean, dependency);
            }
        }

        // Injection setters
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Autowired.class) && method.getName().startsWith("set")) {
                Class<?> paramType = method.getParameterTypes()[0];
                Object dependency = beans.get(paramType.getName());
                if (dependency == null) {
                    dependency = createBean(paramType);
                }
                method.invoke(bean, dependency);
            }
        }
    }

    public Object getBean(String className) {
        return beans.get(className);
    }

    public <T> T getBean(Class<T> clazz) {
        return clazz.cast(beans.get(clazz.getName()));
    }
}
