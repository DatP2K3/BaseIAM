package com.online.pdai.repository.impl;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;

import org.springframework.util.StringUtils;

import com.online.pdai.dto.request.UserSearchRequest;
import com.online.pdai.entity.User;
import com.online.pdai.repository.extend.UserRepositoryExtend;
import com.online.pdai.support.utils.DateUtil;
import com.online.pdai.support.utils.QueryUtils;

public class UserRepositoryImpl implements UserRepositoryExtend {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<User> search(UserSearchRequest query) {
        Map<String, Object> values = new HashMap<>();
        StringBuilder sql = new StringBuilder();
        sql.append("select e from User e ")
                .append(createWhereQuery(query.getKeyword(), query.getFromDate(), query.getToDate(), values))
                .append(QueryUtils.createDefaultOrderQuery());

        TypedQuery<User> searchQuery = entityManager.createQuery(sql.toString(), User.class);
        values.forEach(searchQuery::setParameter);

        return searchQuery.getResultList();
    }

    private String createWhereQuery(String keyword, LocalDate fromDate, LocalDate toDate, Map<String, Object> values) {
        StringBuilder sql = new StringBuilder();
        sql.append("where 1 = 1 ");
        if (StringUtils.hasText(keyword)) {
            sql.append("and (e.fullName LIKE :keyword ");
            sql.append("or e.email LIKE :keyword ");
            sql.append("or e.userName LIKE :keyword ");
            sql.append("or e.phoneNumber LIKE :keyword) ");
            values.put("keyword", QueryUtils.getFullStringParam(keyword));
        }

        if (fromDate != null) {
            sql.append("and e.created_at >= :fromDate ");
            values.put("fromDate", DateUtil.getStartOfDayInstant(fromDate));
        }
        if (toDate != null) {
            sql.append("and e.created_at <= :toDate ");
            values.put("toDate", DateUtil.getEndOfDayInstant(toDate));
        }

        return sql.toString();
    }

    @Override
    public Long count(UserSearchRequest query) {
        Map<String, Object> values = new HashMap<>();
        StringBuilder sql = new StringBuilder();
        sql.append("select count(e) from User e ")
                .append(createWhereQuery(query.getKeyword(), query.getFromDate(), query.getToDate(), values));
        Query searchQuery = entityManager.createQuery(sql.toString(), Long.class);
        values.forEach(searchQuery::setParameter);
        return (Long) searchQuery.getSingleResult();
    }
}
