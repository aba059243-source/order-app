import { test, expect } from '@playwright/test';

const studentId = '202310472';

test.describe('Orders API', () => {
  test('creates a valid order and calculates the discounted total', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: studentId,
        quantity: 2,
        unitPrice: 60
      }
    });

    expect(response.status()).toBe(201);

    const order = await response.json();
    expect(order.id).toBeTruthy();
    expect(order.customerId).toBe(studentId);
    expect(order.status).toBe('PAID');
    expect(order.total).toBeCloseTo(108, 2);
  });

  test('rejects an empty customer id', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: '', quantity: 1, unitPrice: 25 }
    });

    expect(response.status()).toBe(400);
  });

  test('rejects a quantity of zero', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: studentId, quantity: 0, unitPrice: 25 }
    });

    expect(response.status()).toBe(400);
  });

  test('returns 404 when an order id does not exist', async ({ request }) => {
    const response = await request.get('/api/orders/order-that-does-not-exist');

    expect(response.status()).toBe(404);
  });

  test('allows a created order to be read back', async ({ request }) => {
    const createResponse = await request.post('/api/orders', {
      data: { customerId: studentId, quantity: 2, unitPrice: 20 }
    });

    expect(createResponse.status()).toBe(201);
    const createdOrder = await createResponse.json();

    const readResponse = await request.get(`/api/orders/${createdOrder.id}`);

    expect(readResponse.status()).toBe(200);
    const readOrder = await readResponse.json();
    expect(readOrder.id).toBe(createdOrder.id);
    expect(readOrder.customerId).toBe(studentId);
    expect(readOrder.total).toBe(40);
    expect(readOrder.status).toBe('PAID');
  });
});
