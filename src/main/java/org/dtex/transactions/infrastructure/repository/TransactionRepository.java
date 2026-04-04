package org.dtex.transactions.infrastructure.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.infrastructure.entity.TransactionEntity;
import org.dtex.transactions.infrastructure.mapper.TransactionEntityMapper;
import org.dtex.transactions.model.FxOperationType;
import org.dtex.transactions.model.TransactionType;

import org.jboss.logging.Logger;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * Repository responsible for persistence operations for {@link Transaction} aggregates.
 * Uses JPA and converts between domain objects and persistence entities.
 *
 * <p>This class encapsulates all database access for Transactions and ensures
 * that the domain layer remains persistence-agnostic following DDD & Clean Architecture principles.</p>
 */
@ApplicationScoped
public class TransactionRepository {

    private static final Logger LOG = Logger.getLogger(TransactionRepository.class);

    @Inject
    EntityManager em;

    // -----------------------------------------------------------------------
    @Transactional
    public void save(Transaction transaction) {
        LOG.debugf("Saving transaction id=%s", transaction.getTransactionId());
        em.persist(TransactionEntityMapper.toEntity(transaction));
    }

    // -----------------------------------------------------------------------
    public Transaction findById(String id) {
        TransactionEntity e = em.find(TransactionEntity.class, id);
        return e != null ? TransactionEntityMapper.toDomain(e) : null;
    }

    // -----------------------------------------------------------------------
    public List<Transaction> findAll() {
        return em.createQuery(
                        "SELECT t FROM TransactionEntity t",
                        TransactionEntity.class
                ).getResultList()
                .stream()
                .map(TransactionEntityMapper::toDomain)
                .toList();
    }

    // -----------------------------------------------------------------------
    public List<Transaction> findFiltered(
            String sourceAccountId,
            TransactionType type,
            String currency,
            Date createdAt
    ) {
        StringBuilder jpql = new StringBuilder(
                "SELECT t FROM TransactionEntity t WHERE 1=1 "
        );

        if (sourceAccountId != null) jpql.append("AND t.sourceAccountId = :sourceAccountId ");
        if (type != null) jpql.append("AND t.transactionType = :type ");
        if (currency != null)
            jpql.append("AND (t.currency = :currency OR t.sourceCurrency = :currency) ");
        if (createdAt != null)
            jpql.append("AND FUNCTION('DATE', t.createdAt) = :createdAt ");

        TypedQuery<TransactionEntity> query =
                em.createQuery(jpql.toString(), TransactionEntity.class);

        if (sourceAccountId != null) query.setParameter("sourceAccountId", sourceAccountId);
        if (type != null) query.setParameter("type", type.name());
        if (currency != null) query.setParameter("currency", currency);
        if (createdAt != null) {
            LocalDate dateOnly = createdAt.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            query.setParameter("createdAt", dateOnly);
        }

        return query.getResultList()
                .stream()
                .map(TransactionEntityMapper::toDomain)
                .toList();
    }

    // -----------------------------------------------------------------------
    @Transactional
    public void update(Transaction transaction) {
        em.merge(TransactionEntityMapper.toEntity(transaction));
    }



    /**
     * Counts how many FX transactions were created on a given date
     * for a specific source account and operation type (BUY or SELL).
     *
     * @param date the date (only day precision is used)
     * @param accountId the source account ID to filter by
     * @param operation the FX operation type (BUY or SELL)
     * @return number of matching FX transactions
     */
    public long countFxByDateAccountAndOperation(Date date, String accountId, FxOperationType operation) {
        LOG.debugf("Counting FX transactions for date=%s, accountId=%s, operation=%s",
                date, accountId, operation);

        LocalDate localDate = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(t) FROM TransactionEntity t " +
                        "WHERE FUNCTION('DATE', t.createdAt) = :createdDate " +
                        "AND t.sourceAccountId = :accountId " +
                        "AND t.fxOperation = :operation",
                Long.class
        );

        query.setParameter("createdDate", localDate);
        query.setParameter("accountId", accountId);
        query.setParameter("operation", operation.name());

        return query.getSingleResult();
    }

}