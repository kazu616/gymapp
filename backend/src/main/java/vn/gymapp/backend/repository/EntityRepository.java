package vn.gymapp.backend.repository;

import jakarta.persistence.*;
import java.util.*;
import org.hibernate.Hibernate;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.support.Repositories;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.Branch;

@Repository
@Transactional
public class EntityRepository {
    @PersistenceContext private EntityManager em;
    private final Repositories repositories;
    private final BranchRepository branches;
    public EntityRepository(ApplicationContext context, BranchRepository branches) {
        this.repositories = new Repositories(context);
        this.branches = branches;
    }

    @SuppressWarnings("unchecked")
    private JpaRepository<Object, Object> repository(Class<?> type) {
        return (JpaRepository<Object, Object>) repositories.getRepositoryFor(type).orElseThrow();
    }

    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    public List<?> catalogRows(Class<?> type, Long branch, boolean branchProfile) {
        JpaRepository<Object, Object> repo = repository(type);
        if (branch == null) return repo.findAll();
        Specification<Object> scope = (root, query, builder) ->
                builder.equal(root.get(branchProfile ? "id" : "branchId"), branch);
        return ((JpaSpecificationExecutor<Object>) repo).findAll(scope);
    }

    // Public entity fields must be read from the initialized instance, not a lazy proxy.
    public <T> T unwrap(Object value, Class<T> type) {
        return value == null ? null : type.cast(Hibernate.unproxy(value));
    }

    public <T> List<T> unwrap(List<T> values, Class<T> type) {
        return values.stream().map(value -> unwrap(value, type)).toList();
    }

    @Transactional(readOnly = true)
    public <T> T get(Class<T> type, Object id) {
        return unwrap(repository(type).findById(id).orElse(null), type);
    }

    @Transactional(readOnly = true)
    public <T> T fresh(Class<T> type, Object id) {
        T entity = get(type, id);
        if (entity != null) em.refresh(entity);
        return entity;
    }

    public Object save(Object entity) {
        return repository(Hibernate.getClass(entity)).saveAndFlush(entity);
    }

    public Object identifier(Object entity) {
        return em.getEntityManagerFactory().getPersistenceUnitUtil().getIdentifier(entity);
    }

    public void remove(Object entity){if(entity!=null){repository(Hibernate.getClass(entity)).delete(entity);em.flush();}}
    public void lockBranch(long id){
        Branch entity = branches.lockById(id);
        if(entity!=null)em.refresh(entity,LockModeType.PESSIMISTIC_WRITE);
    }
    public void flush(){em.flush();}
    public void flushAndClear(){em.flush();em.clear();}
}
