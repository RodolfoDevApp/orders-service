package com.eventshop.orders.orders_service.infrastructure.persistence.order;

import com.eventshop.orders.orders_service.application.ports.out.OrderRepository;
import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.OrderStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaOrderRepositoryAdapter implements OrderRepository {

    private final JpaOrderEntityRepository jpaRepository;
    private final EntityManager entityManager;

    public JpaOrderRepositoryAdapter(JpaOrderEntityRepository jpaRepository,
                                     EntityManager entityManager) {
        this.jpaRepository = jpaRepository;
        this.entityManager = entityManager;
    }

    @Override
    public void save(Order order) {
        OrderEntity entity = OrderEntity.fromDomain(order);
        jpaRepository.save(entity);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(OrderEntity::toDomain);
    }

    @Override
    public List<Order> findPage(int page,
                                int pageSize,
                                UUID userId,
                                OrderStatus status,
                                Instant fromCreatedAt,
                                Instant toCreatedAt) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrderEntity> cq = cb.createQuery(OrderEntity.class);
        Root<OrderEntity> root = cq.from(OrderEntity.class);

        List<Predicate> predicates = new ArrayList<>();

        if (userId != null) {
            predicates.add(cb.equal(root.get("userId"), userId));
        }
        if (status != null) {
            predicates.add(cb.equal(root.get("status"), status));
        }
        if (fromCreatedAt != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromCreatedAt));
        }
        if (toCreatedAt != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), toCreatedAt));
        }

        if (!predicates.isEmpty()) {
            cq.where(predicates.toArray(new Predicate[0]));
        }

        // orden por fecha descendente (ajusta si quieres otro)
        cq.orderBy(cb.desc(root.get("createdAt")));

        TypedQuery<OrderEntity> query = entityManager.createQuery(cq);
        query.setFirstResult(page * pageSize);
        query.setMaxResults(pageSize);

        List<OrderEntity> entities = query.getResultList();

        List<Order> result = new ArrayList<>();
        for (OrderEntity entity : entities) {
            result.add(entity.toDomain());
        }
        return result;
    }

    @Override
    public long countFiltered(UUID userId,
                              OrderStatus status,
                              Instant fromCreatedAt,
                              Instant toCreatedAt) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<OrderEntity> root = cq.from(OrderEntity.class);

        List<Predicate> predicates = new ArrayList<>();

        if (userId != null) {
            predicates.add(cb.equal(root.get("userId"), userId));
        }
        if (status != null) {
            predicates.add(cb.equal(root.get("status"), status));
        }
        if (fromCreatedAt != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromCreatedAt));
        }
        if (toCreatedAt != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), toCreatedAt));
        }

        if (!predicates.isEmpty()) {
            cq.where(predicates.toArray(new Predicate[0]));
        }

        cq.select(cb.count(root));

        return entityManager.createQuery(cq).getSingleResult();
    }
}
