package vn.gymapp.backend.data;

import jakarta.persistence.*;
import java.beans.Introspector;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.hibernate.Hibernate;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.data.entity.*;

/** Entity persistence plus the existing API's snake_case map boundary. No native business SQL. */
@Repository
@Transactional
public class EntityAccess {
    @PersistenceContext private EntityManager em;
    private final ApplicationContext context;
    public static final Map<String,Class<?>> TYPES=Map.ofEntries(
        Map.entry("tenant",Tenant.class),Map.entry("branch",Branch.class),Map.entry("license_sale",LicenseSale.class),
        Map.entry("staff_account",StaffAccount.class),Map.entry("member",Member.class),Map.entry("service",GymService.class),
        Map.entry("plan",Plan.class),Map.entry("plan_service",PlanService.class),Map.entry("membership",Membership.class),
        Map.entry("day_pass",DayPass.class),Map.entry("attendance",Attendance.class),Map.entry("equipment",Equipment.class),
        Map.entry("equipment_repair",EquipmentRepair.class),Map.entry("branch_month_cost",BranchMonthCost.class),Map.entry("payment_order",PaymentOrder.class));
    public EntityAccess(ApplicationContext context){this.context=context;}
    @SuppressWarnings("unchecked")
    private JpaRepository<Object,Object> repository(Class<?> type){
        return (JpaRepository<Object,Object>)context.getBean(Introspector.decapitalize(type.getSimpleName()+"Repository"));
    }
    @Transactional(readOnly=true)
    public <T> List<T> query(Class<T> type,String hql,Object... args){
        var q=em.createQuery(hql,type);for(int i=0;i<args.length;i++)q.setParameter(i+1,args[i]);
        return q.getResultList().stream().map(value->type.cast(Hibernate.unproxy(value))).toList();
    }
    @Transactional(readOnly=true)
    public <T> T first(Class<T> type,String hql,Object... args){
        var q=em.createQuery(hql,type);for(int i=0;i<args.length;i++)q.setParameter(i+1,args[i]);
        return q.setMaxResults(1).getResultList().stream().findFirst().map(value->type.cast(Hibernate.unproxy(value))).orElse(null);
    }
    @Transactional(readOnly=true)
    public long count(String hql,Object... args){
        var q=em.createQuery(hql,Long.class);for(int i=0;i<args.length;i++)q.setParameter(i+1,args[i]);return q.getSingleResult();
    }
    @Transactional(readOnly=true)
    public <T> T get(Class<T> type,Object id){return type.cast(Hibernate.unproxy(em.find(type,id)));}
    @Transactional(readOnly=true)
    public <T> T fresh(Class<T> type,Object id){var value=em.find(type,id);if(value!=null)em.refresh(value);return type.cast(Hibernate.unproxy(value));}
    public Map<String,Object> row(Object entity){
        if(entity==null)return null;entity=Hibernate.unproxy(entity);var result=new LinkedHashMap<String,Object>();
        try{for(Field field:entity.getClass().getFields()){var column=field.getAnnotation(Column.class);if(column!=null)result.put(column.name(),field.get(entity));}}
        catch(IllegalAccessException e){throw new IllegalStateException(e);}return result;
    }
    public List<Map<String,Object>> rows(Collection<?> values){return values.stream().map(this::row).toList();}
    public Object create(String table,Map<String,Object> values){
        try{
            Class<?> type=TYPES.get(table);Object entity=type.getConstructor().newInstance();fill(entity,values);
            Object saved=repository(type).saveAndFlush(entity);
            if(saved instanceof BranchMonthCost cost)return cost.periodMonth;
            if(saved instanceof PlanService link)return new PlanServiceId(link.planId,link.serviceId);
            return type.getField("id").get(saved);
        }catch(ReflectiveOperationException e){throw new IllegalArgumentException("Không ánh xạ được dữ liệu entity.",e);}
    }
    public void update(Object entity,Map<String,Object> values){if(entity==null)return;fill(entity,values);repository(Hibernate.getClass(entity)).saveAndFlush(entity);}
    public void remove(Object entity){if(entity!=null){repository(Hibernate.getClass(entity)).delete(entity);em.flush();}}
    public void lockBranch(long id){
        var entity=em.find(Branch.class,id,LockModeType.PESSIMISTIC_WRITE);
        if(entity!=null)em.refresh(entity,LockModeType.PESSIMISTIC_WRITE);
    }
    public void flush(){em.flush();}
    public void flushAndClear(){em.flush();em.clear();}
    private void fill(Object entity,Map<String,Object> values){
        entity=Hibernate.unproxy(entity);
        try{for(Field field:entity.getClass().getFields()){
            var column=field.getAnnotation(Column.class);if(column==null||!column.updatable()||!values.containsKey(column.name()))continue;
            field.set(entity,convert(values.get(column.name()),field.getType()));
        }}catch(IllegalAccessException e){throw new IllegalStateException(e);}
    }
    private Object convert(Object value,Class<?> type){
        if(value==null||type.isInstance(value))return value;
        String text=value.toString();
        if(type==Long.class)return Long.valueOf(text);if(type==Integer.class)return Integer.valueOf(text);
        if(type==BigDecimal.class)return new BigDecimal(text);
        if(type==Boolean.class)return value instanceof Number n?n.intValue()!=0:Boolean.valueOf(text);
        if(type==LocalDate.class)return LocalDate.parse(text);
        if(type==LocalTime.class)return LocalTime.parse(text);
        if(type==LocalDateTime.class)return LocalDateTime.parse(text.replace(' ','T'));
        if(type==String.class)return text;throw new IllegalArgumentException("Kiểu dữ liệu entity không hợp lệ.");
    }
}
