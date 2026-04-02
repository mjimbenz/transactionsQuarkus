package org.dtex.transactions.infrastructure.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.infrastructure.entity.TransactionEntity;
import org.dtex.transactions.infrastructure.mapper.TransactionEntityMapper;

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
