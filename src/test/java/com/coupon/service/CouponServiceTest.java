package com.coupon.service;

import com.coupon.dto.ApplyCouponRequest;
import com.coupon.dto.ApplyCouponResponse;
import com.coupon.dto.CouponResponse;
import com.coupon.dto.CreateCouponRequest;
import com.coupon.exception.GeneralException;
import com.coupon.exception.NotFoundException;
import com.coupon.model.Client;
import com.coupon.model.Coupon;
import com.coupon.model.Product;
import com.coupon.model.Purchase;
import com.coupon.model.type.CouponStatus;
import com.coupon.model.type.DiscountType;
import com.coupon.repository.ClientRepository;
import com.coupon.repository.CouponRepository;
import com.coupon.repository.ProductRepository;
import com.coupon.repository.PurchaseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    private static final Long COUPON_ID = 1L;
    private static final Long CLIENT_ID = 10L;
    private static final Long PRODUCT_ID = 20L;
    private static final String COUPON_CODE = "DESC10";
    private static final String CLIENT_FIRST_NAME = "Fabian";
    private static final String PRODUCT_NAME = "Laptop";
    private static final Integer QUANTITY = 2;

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PurchaseRepository purchaseRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private CouponService couponService;

    // ---------- create ----------
    @Test
    @DisplayName("Debe crear el cupón exitosamente cuando el código no existe")
    void create_deberiaCrearCuponExitosamente() {
        CreateCouponRequest request = buildCreateRequest();

        when(couponRepository.existsByCode(COUPON_CODE)).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        couponService.create(request);

        ArgumentCaptor<Coupon> captor = ArgumentCaptor.forClass(Coupon.class);
        verify(couponRepository, times(1)).save(captor.capture());

        Coupon saved = captor.getValue();
        assertEquals(COUPON_CODE, saved.getCode());
        assertEquals(CouponStatus.ACTIVE, saved.getStatus());
        assertEquals(0, saved.getUsageCount());
    }

    @Test
    @DisplayName("Debe lanzar excepción si el código del cupón ya existe")
    void create_deberiaLanzarExcepcionSiCodigoYaExiste() {
        CreateCouponRequest request = buildCreateRequest();

        when(couponRepository.existsByCode(COUPON_CODE)).thenReturn(true);

        assertThrows(GeneralException.class, () -> couponService.create(request));

        verify(couponRepository, never()).save(any(Coupon.class));
    }

    // ---------- getByd ----------
    @Test
    @DisplayName("Debe retornar el cupón cuando existe")
    void getByd_deberiaRetornarCuponExistente() {
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, null);

        when(couponRepository.findById(COUPON_ID)).thenReturn(Optional.of(coupon));

        CouponResponse response = couponService.getByd(COUPON_ID);

        assertEquals(COUPON_CODE, response.getCode());
        verify(couponRepository, times(1)).findById(COUPON_ID);
    }

    @Test
    @DisplayName("Debe lanzar excepción si el cupón no existe")
    void getByd_deberiaLanzarExcepcionSiNoExiste() {
        when(couponRepository.findById(COUPON_ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> couponService.getByd(COUPON_ID));
    }

    // ---------- getAll ----------
    @Test
    @DisplayName("Debe retornar la lista de cupones existentes")
    void getAll_deberiaRetornarListaDeCupones() {
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, null);

        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        List<CouponResponse> response = couponService.getAll();

        assertEquals(1, response.size());
        assertEquals(COUPON_CODE, response.get(0).getCode());
    }

    @Test
    @DisplayName("Debe retornar una lista vacía si no hay cupones")
    void getAll_deberiaRetornarListaVaciaSiNoHayCupones() {
        when(couponRepository.findAll()).thenReturn(List.of());

        List<CouponResponse> response = couponService.getAll();

        assertTrue(response.isEmpty());
    }

    // ---------- apply ----------
    @Test
    @DisplayName("Debe aplicar el cupón porcentual exitosamente")
    void apply_deberiaAplicarCuponPorcentualExitosamente() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();
        Product product = buildProduct(10, new BigDecimal("100"));
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, null);

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode(COUPON_CODE)).thenReturn(Optional.of(coupon));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApplyCouponResponse response = couponService.apply(request);

        // subtotal = 200, discount 10% = 20, total = 180
        assertEquals(new BigDecimal("200"), response.getSubtotal());
        assertEquals(new BigDecimal("20.00"), response.getDiscount());
        assertEquals(new BigDecimal("180.00"), response.getTotal());
        assertEquals(8, product.getStock());
        assertEquals(1, coupon.getUsageCount());

        verify(purchaseRepository, times(1)).save(any(Purchase.class));
        verify(couponRepository, times(1)).save(coupon);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("Debe aplicar el cupón de monto fijo exitosamente")
    void apply_deberiaAplicarCuponMontoFijoExitosamente() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();
        Product product = buildProduct(10, new BigDecimal("100"));
        Coupon coupon = buildCoupon(DiscountType.FIXED_AMOUNT, new BigDecimal("15"), null);

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode(COUPON_CODE)).thenReturn(Optional.of(coupon));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApplyCouponResponse response = couponService.apply(request);

        assertEquals(new BigDecimal("15"), response.getDiscount());
        assertEquals(new BigDecimal("185"), response.getTotal());
    }

    @Test
    @DisplayName("Debe limitar el descuento al monto máximo configurado")
    void apply_deberiaAplicarLimiteMaximoDeDescuento() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();
        Product product = buildProduct(10, new BigDecimal("100"));
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, new BigDecimal("5"));

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode(COUPON_CODE)).thenReturn(Optional.of(coupon));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApplyCouponResponse response = couponService.apply(request);

        // subtotal = 200, discount 10% = 20 -> capped at maxDiscountAmount 5
        assertEquals(new BigDecimal("5"), response.getDiscount());
        assertEquals(new BigDecimal("195"), response.getTotal());
    }

    @Test
    @DisplayName("Debe lanzar excepción si el cliente no existe")
    void apply_deberiaLanzarExcepcionSiClienteNoExiste() {
        ApplyCouponRequest request = buildApplyRequest();

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> couponService.apply(request));

        verify(purchaseRepository, never()).save(any(Purchase.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si el producto no existe")
    void apply_deberiaLanzarExcepcionSiProductoNoExiste() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> couponService.apply(request));

        verify(purchaseRepository, never()).save(any(Purchase.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si el cupón no existe")
    void apply_deberiaLanzarExcepcionSiCuponNoExiste() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();
        Product product = buildProduct(10, new BigDecimal("100"));

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode(COUPON_CODE)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> couponService.apply(request));

        verify(purchaseRepository, never()).save(any(Purchase.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si el cupón está inactivo")
    void apply_deberiaLanzarExcepcionSiCuponInactivo() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();
        Product product = buildProduct(10, new BigDecimal("100"));
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, null);
        coupon.setStatus(CouponStatus.INACTIVE);

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode(COUPON_CODE)).thenReturn(Optional.of(coupon));

        assertThrows(GeneralException.class, () -> couponService.apply(request));

        verify(purchaseRepository, never()).save(any(Purchase.class));
    }


    @Test
    @DisplayName("Debe lanzar excepción si el cupón ya venció")
    void apply_deberiaLanzarExcepcionSiCuponVencido() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();
        Product product = buildProduct(10, new BigDecimal("100"));
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, null);
        coupon.setValidFrom(LocalDateTime.now().minusDays(10));
        coupon.setValidUntil(LocalDateTime.now().minusDays(1));

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode(COUPON_CODE)).thenReturn(Optional.of(coupon));

        assertThrows(GeneralException.class, () -> couponService.apply(request));

        verify(purchaseRepository, never()).save(any(Purchase.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si se excede el límite de uso del cupón")
    void apply_deberiaLanzarExcepcionSiLimiteUsoExcedido() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();
        Product product = buildProduct(10, new BigDecimal("100"));
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, null);
        coupon.setUsageLimit(5);
        coupon.setUsageCount(5);

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode(COUPON_CODE)).thenReturn(Optional.of(coupon));

        assertThrows(GeneralException.class, () -> couponService.apply(request));

        verify(purchaseRepository, never()).save(any(Purchase.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si el stock del producto es insuficiente")
    void apply_deberiaLanzarExcepcionSiStockInsuficiente() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();
        Product product = buildProduct(1, new BigDecimal("100"));
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, null);

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode(COUPON_CODE)).thenReturn(Optional.of(coupon));

        assertThrows(GeneralException.class, () -> couponService.apply(request));

        verify(purchaseRepository, never()).save(any(Purchase.class));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si no se alcanza el monto mínimo de compra")
    void apply_deberiaLanzarExcepcionSiNoAlcanzaMontoMinimo() {
        ApplyCouponRequest request = buildApplyRequest();
        Client client = buildClient();
        Product product = buildProduct(10, new BigDecimal("10"));
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, null);
        coupon.setMinPurchaseAmount(new BigDecimal("1000"));

        when(clientRepository.findById(CLIENT_ID)).thenReturn(Optional.of(client));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode(COUPON_CODE)).thenReturn(Optional.of(coupon));

        assertThrows(GeneralException.class, () -> couponService.apply(request));

        verify(purchaseRepository, never()).save(any(Purchase.class));
    }

    // ---------- deactivate ----------
    @Test
    @DisplayName("Debe desactivar el cupón exitosamente")
    void deactivate_deberiaDesactivarCuponExitosamente() {
        Coupon coupon = buildCoupon(DiscountType.PERCENTAGE, BigDecimal.TEN, null);

        when(couponRepository.findById(COUPON_ID)).thenReturn(Optional.of(coupon));
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CouponResponse response = couponService.deactivate(COUPON_ID);

        assertEquals(CouponStatus.INACTIVE, coupon.getStatus());
        verify(couponRepository, times(1)).save(coupon);
    }

    @Test
    @DisplayName("Debe lanzar excepción al desactivar un cupón inexistente")
    void deactivate_deberiaLanzarExcepcionSiNoExiste() {
        when(couponRepository.findById(COUPON_ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> couponService.deactivate(COUPON_ID));

        verify(couponRepository, never()).save(any(Coupon.class));
    }

    private CreateCouponRequest buildCreateRequest() {
        CreateCouponRequest request = new CreateCouponRequest();
        request.setCode(COUPON_CODE);
        request.setDescription("10% off");
        request.setDiscountType(DiscountType.PERCENTAGE);
        request.setDiscountValue(BigDecimal.TEN);
        request.setMinPurchaseAmount(BigDecimal.ZERO);
        request.setMaxDiscountAmount(null);
        request.setUsageLimit(100);
        request.setValidFrom(LocalDateTime.now().minusDays(1));
        request.setValidUntil(LocalDateTime.now().plusDays(30));
        return request;
    }

    private ApplyCouponRequest buildApplyRequest() {
        ApplyCouponRequest request = new ApplyCouponRequest();
        request.setClientId(CLIENT_ID);
        request.setProductId(PRODUCT_ID);
        request.setCouponCode(COUPON_CODE);
        request.setQuantity(QUANTITY);
        return request;
    }

    private Client buildClient() {
        Client client = new Client();
        client.setId(CLIENT_ID);
        client.setFirstName(CLIENT_FIRST_NAME);
        return client;
    }

    private Product buildProduct(int stock, BigDecimal price) {
        Product product = new Product();
        product.setId(PRODUCT_ID);
        product.setName(PRODUCT_NAME);
        product.setStock(stock);
        product.setPrice(price);
        return product;
    }

    private Coupon buildCoupon(DiscountType discountType, BigDecimal discountValue, BigDecimal maxDiscountAmount) {
        Coupon coupon = new Coupon();
        coupon.setId(COUPON_ID);
        coupon.setCode(COUPON_CODE);
        coupon.setDescription("10% off");
        coupon.setDiscountType(discountType);
        coupon.setDiscountValue(discountValue);
        coupon.setMinPurchaseAmount(BigDecimal.ZERO);
        coupon.setMaxDiscountAmount(maxDiscountAmount);
        coupon.setUsageLimit(null);
        coupon.setUsageCount(0);
        coupon.setValidFrom(LocalDateTime.now().minusDays(1));
        coupon.setValidUntil(LocalDateTime.now().plusDays(30));
        coupon.setStatus(CouponStatus.ACTIVE);
        return coupon;
    }
}