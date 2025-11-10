package csu.web.mypetstore.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.domain.Order;
import csu.web.mypetstore.domain.Sequence;
import csu.web.mypetstore.persistance.ItemDao;
import csu.web.mypetstore.persistance.LineItemDao;
import csu.web.mypetstore.persistance.OrderDao;
import csu.web.mypetstore.persistance.SequenceDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The Class OrderService.
 *
 * @author Eduardo Macarron
 */
@Service
public class OrderService {

    private final ItemDao itemDao;
    private final OrderDao orderDao;
    private final SequenceDao sequenceDao;
    private final LineItemDao lineItemDao;

    public OrderService(ItemDao itemDao, OrderDao orderDao, SequenceDao sequenceDao,
                        LineItemDao lineItemDao) {
        this.itemDao = itemDao;
        this.orderDao = orderDao;
        this.sequenceDao = sequenceDao;
        this.lineItemDao = lineItemDao;
    }

    /**
     * Insert order.
     *
     * @param order the order
     */
    @Transactional
    public void insertOrder(Order order) {
        order.setOrderId(getNextId("ordernum"));
        order.getLineItems().forEach(lineItem -> {
            String itemId = lineItem.getItemId();
            Integer increment = lineItem.getQuantity();
            Map<String, Object> param = new HashMap<>(2);
            param.put("itemId", itemId);
            param.put("increment", increment);
            itemDao.updateInventoryQuantity(param);
        });

        orderDao.insertOrder(order);
        orderDao.insertOrderStatus(order);
        order.getLineItems().forEach(lineItem -> {
            lineItem.setOrderId(order.getOrderId());
            lineItemDao.insertLineItem(lineItem);
        });
    }

    /**
     * Gets the order.
     *
     * @param orderId the order id
     * @return the order
     */
    @Transactional
    public Order getOrder(int orderId) {
        Order order = orderDao.getOrder(orderId);
        order.setLineItems(lineItemDao.getLineItemsByOrderId(orderId));

        order.getLineItems().forEach(lineItem -> {
            Item item = itemDao.getItem(lineItem.getItemId());
            item.setQuantity(itemDao.getInventoryQuantity(lineItem.getItemId()));
            lineItem.setItem(item);
        });

        return order;
    }

    /**
     * Gets the orders by username.
     *
     * @param username the username
     * @return the orders by username
     */
    public List<Order> getOrdersByUsername(String username) {
        return orderDao.getOrdersByUsername(username);
    }

    /**
     * Gets the next id.
     *
     * @param name the name
     * @return the next id
     */
    public int getNextId(String name) {
        Sequence sequence = sequenceDao.getSequence(new Sequence(name, -1));
        if (sequence == null) {
            throw new RuntimeException(
                    "Error: A null sequence was returned from the database (could not get next " + name + " sequence).");
        }
        Sequence parameterObject = new Sequence(name, sequence.getNextId() + 1);
        sequenceDao.updateSequence(parameterObject);
        return sequence.getNextId();
    }

}
