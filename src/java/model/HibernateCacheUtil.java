package model;

import org.hibernate.SessionFactory;

public class HibernateCacheUtil {
    public static void clearEntityCache(SessionFactory sessionFactory, Class<?> entityClass) {

        sessionFactory.getCache().evictEntityRegion(entityClass);
    }
}
