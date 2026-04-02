package org.dtex.transactions.infrastructure.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.infrastructure.entity.TransactionEntity;
import org.dtex.transactions.infrastructure.mapper.TransactionEntityMapper;
import org.dtex.transactions.model.TransactionType;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class TransactionRepository {
    @Inject
    EntityManager em;


    @Transactional
    public void save(Transaction transaction) {
        em.persist(TransactionEntityMapper.toEntity(transaction));
    }

    public Transaction findById(String id) {
        TransactionEntity e = em.find(TransactionEntity.class, id);
        return e != null ? TransactionEntityMapper.toDomain(e) : null;
    }

    public List<Transaction> findAll() {
        return em.createQuery("SELECT t FROM TransactionEntity t", TransactionEntity.class)
                .getResultList()
                .stream()
                .map(TransactionEntityMapper::toDomain)
                .collect(Collectors.toList());
    }


    public List<Transaction> findFiltered(
            String sourceAccountId,
            TransactionType type,
            String currency,
            Date createdAt) {

        var jpql = new StringBuilder("SELECT t FROM TransactionEntity t WHERE 1=1 ");

        if (sourceAccountId != null) jpql.append("AND t.sourceAccountId = :sourceAccountId ");
        if (type != null) jpql.append("AND t.transactionType = :type ");
        if (currency != null) jpql.append("AND (t.currency = :currency OR t.sourceCurrency = :currency) ");
        if (createdAt != null) jpql.append("AND DATE(t.createdAt) = :createdAt ");

        var query = em.createQuery(jpql.toString(), TransactionEntity.class);

        if (sourceAccountId != null) query.setParameter("sourceAccountId", sourceAccountId);
        if (type != null) query.setParameter("type", type.toString());
        if (currency != null) query.setParameter("currency", currency);
        if (createdAt != null) query.setParameter("createdAt", createdAt);

        return query.getResultList()
                .stream()
                .map(TransactionEntityMapper::toDomain)
                .toList();
    }


    @Transactional
    public void delete(String id) {
        TransactionEntity e = em.find(TransactionEntity.class, id);
        if (e == null) {
            return;
        }
        Transaction domain = TransactionEntityMapper.toDomain(e);
        domain.cancel();
        em.merge(TransactionEntityMapper.toEntity(domain));
    }

    @Transactional
    public void update(Transaction t) {
        em.merge(TransactionEntityMapper.toEntity(t));
    }

}
