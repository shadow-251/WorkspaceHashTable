package org.uma.ed.datastructures.hashtable;

import org.junit.jupiter.api.*;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Conjunto completo de pruebas unitarias para SeparateChainingHashTable
 *
 * @author Tests generados para verificar la implementación de SeparateChainingHashTable
 */
@DisplayName("SeparateChainingHashTable Tests")
class SeparateChainingHashTableTest {

  @Nested
  @DisplayName("Pruebas de Constructores y Métodos Factory")
  class ConstructoresYFactoryTests {

    @Test
    @DisplayName("Constructor por defecto crea tabla vacía")
    void testConstructorPorDefecto() {
      SeparateChainingHashTable<String> tabla = new SeparateChainingHashTable<>();

      assertNotNull(tabla);
      assertTrue(tabla.isEmpty());
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("Constructor con parámetros válidos crea tabla correctamente")
    void testConstructorConParametros() {
      SeparateChainingHashTable<Integer> tabla = new SeparateChainingHashTable<>(17, 5.0);

      assertNotNull(tabla);
      assertTrue(tabla.isEmpty());
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("Constructor lanza excepción con numChains inválido")
    void testConstructorConNumChainsInvalido() {
      assertThrows(IllegalArgumentException.class, () ->
              new SeparateChainingHashTable<String>(0, 5.0)
      );

      assertThrows(IllegalArgumentException.class, () ->
              new SeparateChainingHashTable<String>(-5, 5.0)
      );
    }

    @Test
    @DisplayName("empty() crea tabla vacía")
    void testEmpty() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      assertNotNull(tabla);
      assertTrue(tabla.isEmpty());
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("withCapacity() crea tabla con capacidad especificada")
    void testWithCapacity() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.withCapacity(100);

      assertNotNull(tabla);
      assertTrue(tabla.isEmpty());

      // Insertar 100 elementos no debería causar rehashing
      IntStream.range(0, 100).forEach(tabla::insert);
      assertEquals(100, tabla.size());
    }

    @Test
    @DisplayName("withCapacity() lanza excepción con capacidad inválida")
    void testWithCapacityInvalido() {
      assertThrows(IllegalArgumentException.class, () ->
              SeparateChainingHashTable.withCapacity(0)
      );

      assertThrows(IllegalArgumentException.class, () ->
              SeparateChainingHashTable.withCapacity(-10)
      );
    }

    @Test
    @DisplayName("copyOf() de SeparateChainingHashTable crea copia exacta")
    void testCopyOfSeparateChaining() {
      SeparateChainingHashTable<String> original = SeparateChainingHashTable.empty();
      Arrays.asList("uno", "dos", "tres").forEach(original::insert);

      SeparateChainingHashTable<String> copia = SeparateChainingHashTable.copyOf(original);

      assertEquals(original.size(), copia.size());
      assertTrue(copia.contains("uno"));
      assertTrue(copia.contains("dos"));
      assertTrue(copia.contains("tres"));

      // Verificar que son objetos diferentes
      assertNotSame(original, copia);

      // Modificar copia no afecta original
      copia.insert("cuatro");
      assertFalse(original.contains("cuatro"));
      assertTrue(copia.contains("cuatro"));
    }

    @Test
    @DisplayName("copyOf() de HashTable genérica crea copia correcta")
    void testCopyOfHashTable() {
      HashTable<Integer> original = SeparateChainingHashTable.empty();
      Arrays.asList(1, 2, 3).forEach(original::insert);

      SeparateChainingHashTable<Integer> copia = SeparateChainingHashTable.copyOf(original);

      assertEquals(original.size(), copia.size());
      assertTrue(copia.contains(1));
      assertTrue(copia.contains(2));
      assertTrue(copia.contains(3));
    }

    @Test
    @DisplayName("copyOf() copia correctamente cadenas largas")
    void testCopyOfCadenasLargas() {
      SeparateChainingHashTable<ColisionableKey> original = new SeparateChainingHashTable<>(5, 10.0);

      // Crear muchas claves con colisiones para generar cadenas largas
      List<ColisionableKey> claves = IntStream.range(0, 20)
              .mapToObj(i -> new ColisionableKey(i, 0))
              .collect(Collectors.toList());

      claves.forEach(original::insert);

      SeparateChainingHashTable<ColisionableKey> copia = SeparateChainingHashTable.copyOf(original);

      assertEquals(original.size(), copia.size());
      claves.forEach(key -> assertTrue(copia.contains(key)));
    }
  }

  @Nested
  @DisplayName("Pruebas de isEmpty() y size()")
  class IsEmptyYSizeTests {

    @Test
    @DisplayName("isEmpty() retorna true para tabla vacía")
    void testIsEmptyEnTablaVacia() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      assertTrue(tabla.isEmpty());
    }

    @Test
    @DisplayName("isEmpty() retorna false para tabla no vacía")
    void testIsEmptyEnTablaNoVacia() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      tabla.insert("elemento");
      assertFalse(tabla.isEmpty());
    }

    @Test
    @DisplayName("size() retorna 0 para tabla vacía")
    void testSizeEnTablaVacia() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("size() se incrementa correctamente con inserciones")
    void testSizeConInserciones() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();

      IntStream.range(1, 4).forEach(i -> {
        tabla.insert(i);
        assertEquals(i, tabla.size());
      });
    }

    @Test
    @DisplayName("size() no cambia al insertar duplicados")
    void testSizeConDuplicados() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      tabla.insert("hola");
      assertEquals(1, tabla.size());

      tabla.insert("hola"); // duplicado
      assertEquals(1, tabla.size());
    }

    @Test
    @DisplayName("size() se decrementa con delete()")
    void testSizeConDelete() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();
      Arrays.asList(1, 2, 3).forEach(tabla::insert);
      assertEquals(3, tabla.size());

      tabla.delete(2);
      assertEquals(2, tabla.size());

      tabla.delete(1);
      assertEquals(1, tabla.size());
    }

    @Test
    @DisplayName("size() es 0 después de clear()")
    void testSizeDespuesDeClear() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      Arrays.asList("a", "b", "c").forEach(tabla::insert);

      tabla.clear();
      assertEquals(0, tabla.size());
      assertTrue(tabla.isEmpty());
    }
  }

  @Nested
  @DisplayName("Pruebas de insert()")
  class InsertTests {

    @Test
    @DisplayName("insert() añade elemento a tabla vacía")
    void testInsertEnTablaVacia() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      tabla.insert("primero");

      assertEquals(1, tabla.size());
      assertTrue(tabla.contains("primero"));
    }

    @Test
    @DisplayName("insert() añade múltiples elementos diferentes")
    void testInsertMultiplesElementos() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();

      IntStream.range(0, 10).forEach(tabla::insert);

      assertEquals(10, tabla.size());
      IntStream.range(0, 10).forEach(i -> assertTrue(tabla.contains(i)));
    }

    @Test
    @DisplayName("insert() reemplaza elemento duplicado sin aumentar size")
    void testInsertDuplicado() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      tabla.insert("clave");
      assertEquals(1, tabla.size());

      tabla.insert("clave"); // duplicado
      assertEquals(1, tabla.size());
      assertTrue(tabla.contains("clave"));
    }

    @Test
    @DisplayName("insert() causa rehashing cuando se excede maxLoadFactor")
    void testInsertConRehashing() {
      // Crear tabla pequeña con maxLoadFactor bajo
      SeparateChainingHashTable<Integer> tabla = new SeparateChainingHashTable<>(7, 2.0);

      // Insertar elementos para forzar rehashing
      IntStream.range(0, 50).forEach(tabla::insert);

      assertEquals(50, tabla.size());
      // Verificar que todos los elementos están presentes
      IntStream.range(0, 50).forEach(i -> assertTrue(tabla.contains(i)));
    }

    @Test
    @DisplayName("insert() maneja colisiones correctamente con encadenamiento")
    void testInsertConColisiones() {
      SeparateChainingHashTable<ColisionableKey> tabla = SeparateChainingHashTable.empty();

      // Crear claves que generan colisiones
      ColisionableKey key1 = new ColisionableKey(1, 0);
      ColisionableKey key2 = new ColisionableKey(2, 0);
      ColisionableKey key3 = new ColisionableKey(3, 0);

      tabla.insert(key1);
      tabla.insert(key2);
      tabla.insert(key3);

      assertEquals(3, tabla.size());
      assertTrue(tabla.contains(key1));
      assertTrue(tabla.contains(key2));
      assertTrue(tabla.contains(key3));
    }

    @Test
    @DisplayName("insert() maneja cadenas largas correctamente")
    void testInsertCadenasLargas() {
      // Tabla pequeña para forzar cadenas largas
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(3, 20.0);

      // Insertar muchos elementos con mismo hash
      List<ColisionableKey> claves = IntStream.range(0, 30)
              .mapToObj(i -> new ColisionableKey(i, 0))
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);

      assertEquals(30, tabla.size());
      claves.forEach(key -> assertTrue(tabla.contains(key)));
    }

    @Test
    @DisplayName("insert() con null lanza NullPointerException")
    void testInsertNull() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      // Esto debería lanzar NullPointerException al calcular hashCode
      assertThrows(NullPointerException.class, () -> tabla.insert(null));
    }
  }

  @Nested
  @DisplayName("Pruebas de search()")
  class SearchTests {

    @Test
    @DisplayName("search() retorna null en tabla vacía")
    void testSearchEnTablaVacia() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      assertNull(tabla.search("noExiste"));
    }

    @Test
    @DisplayName("search() encuentra elemento existente")
    void testSearchElementoExistente() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      tabla.insert("encontrame");

      String resultado = tabla.search("encontrame");
      assertEquals("encontrame", resultado);
    }

    @Test
    @DisplayName("search() retorna null para elemento no existente")
    void testSearchElementoNoExistente() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();
      Arrays.asList(1, 2, 3).forEach(tabla::insert);

      assertNull(tabla.search(4));
      assertNull(tabla.search(100));
    }

    @Test
    @DisplayName("search() encuentra elementos en cadenas con colisiones")
    void testSearchEnCadenaConColisiones() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(3, 10.0);

      // Todas estas claves colisionan
      List<ColisionableKey> claves = IntStream.range(0, 10)
              .mapToObj(i -> new ColisionableKey(i, 0))
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);

      // Buscar todas las claves
      claves.forEach(key -> assertEquals(key, tabla.search(key)));
    }

    @Test
    @DisplayName("search() encuentra elementos después de rehashing")
    void testSearchDespuesDeRehashing() {
      SeparateChainingHashTable<Integer> tabla = new SeparateChainingHashTable<>(7, 2.0);

      // Insertar suficientes elementos para forzar rehashing
      IntStream.range(0, 50).forEach(tabla::insert);

      // Verificar que todos se pueden encontrar
      IntStream.range(0, 50).forEach(i -> assertEquals(i, tabla.search(i)));
    }

    @Test
    @DisplayName("search() encuentra primer y último elemento de cadena")
    void testSearchPrimeroYUltimoDeCadena() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(1, 20.0);

      ColisionableKey primero = new ColisionableKey(1, 0);
      ColisionableKey medio = new ColisionableKey(2, 0);
      ColisionableKey ultimo = new ColisionableKey(3, 0);

      tabla.insert(primero);
      tabla.insert(medio);
      tabla.insert(ultimo);

      assertEquals(primero, tabla.search(primero));
      assertEquals(medio, tabla.search(medio));
      assertEquals(ultimo, tabla.search(ultimo));
    }
  }

  @Nested
  @DisplayName("Pruebas de contains()")
  class ContainsTests {

    @Test
    @DisplayName("contains() retorna false en tabla vacía")
    void testContainsEnTablaVacia() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      assertFalse(tabla.contains("cualquiera"));
    }

    @Test
    @DisplayName("contains() retorna true para elemento existente")
    void testContainsElementoExistente() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      tabla.insert("estoy");

      assertTrue(tabla.contains("estoy"));
    }

    @Test
    @DisplayName("contains() retorna false para elemento no existente")
    void testContainsElementoNoExistente() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();
      Arrays.asList(1, 2).forEach(tabla::insert);

      assertFalse(tabla.contains(3));
      assertFalse(tabla.contains(100));
    }

    @Test
    @DisplayName("contains() funciona correctamente con múltiples elementos")
    void testContainsMultiplesElementos() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      List<String> elementos = Arrays.asList("a", "b", "c", "d", "e");

      elementos.forEach(tabla::insert);
      elementos.forEach(elem -> assertTrue(tabla.contains(elem)));

      assertFalse(tabla.contains("f"));
      assertFalse(tabla.contains("z"));
    }

    @Test
    @DisplayName("contains() verifica correctamente en cadenas largas")
    void testContainsEnCadenasLargas() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(2, 20.0);

      List<ColisionableKey> claves = IntStream.range(0, 40)
              .mapToObj(i -> new ColisionableKey(i, i % 2))
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);
      claves.forEach(key -> assertTrue(tabla.contains(key)));

      assertFalse(tabla.contains(new ColisionableKey(100, 0)));
    }
  }

  @Nested
  @DisplayName("Pruebas de delete()")
  class DeleteTests {

    @Test
    @DisplayName("delete() en tabla vacía no causa error")
    void testDeleteEnTablaVacia() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      assertDoesNotThrow(() -> tabla.delete("noExiste"));
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("delete() elimina elemento existente")
    void testDeleteElementoExistente() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      tabla.insert("eliminar");

      assertEquals(1, tabla.size());
      assertTrue(tabla.contains("eliminar"));

      tabla.delete("eliminar");

      assertEquals(0, tabla.size());
      assertFalse(tabla.contains("eliminar"));
    }

    @Test
    @DisplayName("delete() de elemento no existente no cambia tabla")
    void testDeleteElementoNoExistente() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();
      Arrays.asList(1, 2).forEach(tabla::insert);

      tabla.delete(3); // no existe

      assertEquals(2, tabla.size());
      assertTrue(tabla.contains(1));
      assertTrue(tabla.contains(2));
    }

    @Test
    @DisplayName("delete() múltiples elementos")
    void testDeleteMultiplesElementos() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();

      IntStream.range(0, 10).forEach(tabla::insert);

      assertEquals(10, tabla.size());

      List<Integer> aEliminar = Arrays.asList(5, 3, 7);
      aEliminar.forEach(tabla::delete);

      assertEquals(7, tabla.size());
      aEliminar.forEach(num -> assertFalse(tabla.contains(num)));

      Arrays.asList(0, 1, 2, 4, 6, 8, 9)
              .forEach(num -> assertTrue(tabla.contains(num)));
    }

    @Test
    @DisplayName("delete() primer elemento de cadena")
    void testDeletePrimerElementoDeCadena() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(1, 10.0);

      ColisionableKey primero = new ColisionableKey(1, 0);
      ColisionableKey segundo = new ColisionableKey(2, 0);
      ColisionableKey tercero = new ColisionableKey(3, 0);

      tabla.insert(primero);
      tabla.insert(segundo);
      tabla.insert(tercero);

      tabla.delete(tercero); // El último insertado es el primero en la cadena

      assertEquals(2, tabla.size());
      assertFalse(tabla.contains(tercero));
      assertTrue(tabla.contains(primero));
      assertTrue(tabla.contains(segundo));
    }

    @Test
    @DisplayName("delete() elemento intermedio de cadena")
    void testDeleteElementoIntermedioDeCadena() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(1, 10.0);

      List<ColisionableKey> claves = IntStream.range(0, 5)
              .mapToObj(i -> new ColisionableKey(i, 0))
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);

      // Eliminar elemento del medio
      tabla.delete(claves.get(2));

      assertEquals(4, tabla.size());
      assertFalse(tabla.contains(claves.get(2)));

      // Verificar que los demás siguen presentes
      Arrays.asList(0, 1, 3, 4).forEach(i ->
              assertTrue(tabla.contains(claves.get(i)))
      );
    }

    @Test
    @DisplayName("delete() último elemento de cadena")
    void testDeleteUltimoElementoDeCadena() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(1, 10.0);

      ColisionableKey primero = new ColisionableKey(1, 0);
      ColisionableKey segundo = new ColisionableKey(2, 0);

      tabla.insert(primero);
      tabla.insert(segundo);

      tabla.delete(primero); // primero es el último en la cadena

      assertEquals(1, tabla.size());
      assertFalse(tabla.contains(primero));
      assertTrue(tabla.contains(segundo));
    }

    @Test
    @DisplayName("delete() y reinserción funciona correctamente")
    void testDeleteYReinsercion() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      tabla.insert("elemento");
      tabla.delete("elemento");
      tabla.insert("elemento");

      assertEquals(1, tabla.size());
      assertTrue(tabla.contains("elemento"));
    }
  }

  @Nested
  @DisplayName("Pruebas de clear()")
  class ClearTests {

    @Test
    @DisplayName("clear() en tabla vacía no causa problemas")
    void testClearEnTablaVacia() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      assertDoesNotThrow(() -> tabla.clear());
      assertTrue(tabla.isEmpty());
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("clear() elimina todos los elementos")
    void testClearEliminaTodos() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();

      IntStream.range(0, 50).forEach(tabla::insert);

      assertEquals(50, tabla.size());

      tabla.clear();

      assertEquals(0, tabla.size());
      assertTrue(tabla.isEmpty());

      IntStream.range(0, 50).forEach(i -> assertFalse(tabla.contains(i)));
    }

    @Test
    @DisplayName("clear() elimina todas las cadenas")
    void testClearEliminaTodasLasCadenas() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(3, 20.0);

      // Crear cadenas largas
      List<ColisionableKey> claves = IntStream.range(0, 30)
              .mapToObj(i -> new ColisionableKey(i, i % 3))
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);
      assertEquals(30, tabla.size());

      tabla.clear();

      assertEquals(0, tabla.size());
      assertTrue(tabla.isEmpty());
      claves.forEach(key -> assertFalse(tabla.contains(key)));
    }

    @Test
    @DisplayName("clear() permite reinsertar elementos")
    void testClearYReinsercion() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      Arrays.asList("a", "b").forEach(tabla::insert);
      tabla.clear();

      assertTrue(tabla.isEmpty());

      Arrays.asList("c", "d").forEach(tabla::insert);

      assertEquals(2, tabla.size());
      assertTrue(tabla.contains("c"));
      assertTrue(tabla.contains("d"));
      assertFalse(tabla.contains("a"));
      assertFalse(tabla.contains("b"));
    }
  }

  @Nested
  @DisplayName("Pruebas de Iterator")
  class IteratorTests {

    @Test
    @DisplayName("iterator() en tabla vacía no tiene elementos")
    void testIteratorEnTablaVacia() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      Iterator<String> it = tabla.iterator();

      assertFalse(it.hasNext());
    }

    @Test
    @DisplayName("iterator() recorre todos los elementos")
    void testIteratorRecorreTodos() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();
      List<Integer> insertados = Arrays.asList(1, 2, 3, 4, 5);

      insertados.forEach(tabla::insert);

      List<Integer> recorridos = new ArrayList<>();
      tabla.forEach(recorridos::add);

      assertEquals(insertados.size(), recorridos.size());
      assertTrue(recorridos.containsAll(insertados));
    }

    @Test
    @DisplayName("iterator() lanza NoSuchElementException cuando no hay más elementos")
    void testIteratorNoSuchElement() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();
      tabla.insert("unico");

      Iterator<String> it = tabla.iterator();
      assertTrue(it.hasNext());
      assertEquals("unico", it.next());
      assertFalse(it.hasNext());

      assertThrows(NoSuchElementException.class, () -> it.next());
    }

    @Test
    @DisplayName("iterator() recorre elementos en múltiples cadenas")
    void testIteratorMultiplesCadenas() {
      SeparateChainingHashTable<Integer> tabla = new SeparateChainingHashTable<>(5, 10.0);

      // Insertar elementos que se distribuyen en diferentes cadenas
      IntStream.range(0, 25).forEach(tabla::insert);

      Set<Integer> recorridos = new HashSet<>();
      tabla.forEach(recorridos::add);

      assertEquals(25, recorridos.size());
      IntStream.range(0, 25).forEach(i -> assertTrue(recorridos.contains(i)));
    }

    @Test
    @DisplayName("múltiples iteradores pueden coexistir")
    void testMultiplesIteradores() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();
      Arrays.asList(1, 2, 3).forEach(tabla::insert);

      Iterator<Integer> it1 = tabla.iterator();
      Iterator<Integer> it2 = tabla.iterator();

      assertTrue(it1.hasNext());
      assertTrue(it2.hasNext());

      it1.next();
      assertTrue(it2.hasNext()); // it2 no se ve afectado
    }

    @Test
    @DisplayName("iterator() funciona con cadenas largas")
    void testIteratorCadenasLargas() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(2, 50.0);

      // Crear cadenas muy largas
      List<ColisionableKey> claves = IntStream.range(0, 100)
              .mapToObj(i -> new ColisionableKey(i, i % 2))
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);

      List<ColisionableKey> recorridos = new ArrayList<>();
      tabla.forEach(recorridos::add);

      assertEquals(100, recorridos.size());
      claves.forEach(key -> assertTrue(recorridos.contains(key)));
    }

    @Test
    @DisplayName("iterator() funciona con tabla grande")
    void testIteratorTablaGrande() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();
      int numElementos = 100;

      IntStream.range(0, numElementos).forEach(tabla::insert);

      long contador = 0;
      for (Integer num : tabla) {
        assertNotNull(num);
        contador++;
      }

      assertEquals(numElementos, contador);
    }
  }

  @Nested
  @DisplayName("Pruebas de Casos Especiales y Edge Cases")
  class CasosEspecialesTests {

    @Test
    @DisplayName("tabla maneja correctamente load factor alto")
    void testLoadFactorAlto() {
      SeparateChainingHashTable<Integer> tabla = new SeparateChainingHashTable<>(7, 10.0);

      // Insertar muchos elementos sin rehashing
      IntStream.range(0, 100).forEach(tabla::insert);

      assertEquals(100, tabla.size());

      // Verificar que todos se pueden buscar
      IntStream.range(0, 100).forEach(i -> assertTrue(tabla.contains(i)));
    }

    @Test
    @DisplayName("tabla maneja elementos con mismo hashCode")
    void testElementosMismoHashCode() {
      SeparateChainingHashTable<ColisionableKey> tabla = SeparateChainingHashTable.empty();

      // Todas estas claves tienen el mismo hashCode
      IntStream.range(0, 20)
              .mapToObj(i -> new ColisionableKey(i, 42))
              .forEach(tabla::insert);

      assertEquals(20, tabla.size());
    }

    @Test
    @DisplayName("operaciones después de múltiples rehashings")
    void testMultiplesRehashings() {
      SeparateChainingHashTable<Integer> tabla = new SeparateChainingHashTable<>(5, 1.5);

      // Forzar múltiples rehashings
      IntStream.range(0, 200).forEach(tabla::insert);

      assertEquals(200, tabla.size());

      // Eliminar algunos
      IntStream.range(0, 50).forEach(tabla::delete);

      assertEquals(150, tabla.size());

      // Verificar búsquedas
      IntStream.range(0, 50).forEach(i -> assertFalse(tabla.contains(i)));
      IntStream.range(50, 200).forEach(i -> assertTrue(tabla.contains(i)));
    }

    @Test
    @DisplayName("tabla vacía después de insertar y eliminar todos")
    void testVaciarTablaCompletamente() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      List<String> elementos = Arrays.asList("a", "b", "c", "d", "e");
      elementos.forEach(tabla::insert);

      assertEquals(5, tabla.size());

      elementos.forEach(tabla::delete);

      assertEquals(0, tabla.size());
      assertTrue(tabla.isEmpty());
    }

    @Test
    @DisplayName("cadenas muy largas funcionan correctamente")
    void testCadenasMuyLargas() {
      // Una sola cadena con muchos elementos
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(1, 200.0);

      List<ColisionableKey> claves = IntStream.range(0, 100)
              .mapToObj(i -> new ColisionableKey(i, 0))
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);

      assertEquals(100, tabla.size());

      // Buscar todos
      claves.forEach(key -> assertTrue(tabla.contains(key)));

      // Eliminar la mitad
      claves.stream().limit(50).forEach(tabla::delete);

      assertEquals(50, tabla.size());
      claves.stream().limit(50).forEach(key -> assertFalse(tabla.contains(key)));
      claves.stream().skip(50).forEach(key -> assertTrue(tabla.contains(key)));
    }

    @Test
    @DisplayName("toString() no lanza excepción")
    void testToString() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();

      assertDoesNotThrow(() -> {
        String str = tabla.toString();
        assertNotNull(str);
      });

      Arrays.asList(1, 2).forEach(tabla::insert);

      assertDoesNotThrow(() -> {
        String str = tabla.toString();
        assertNotNull(str);
      });
    }
  }

  @Nested
  @DisplayName("Pruebas de Integración")
  class IntegracionTests {

    @Test
    @DisplayName("Integración: secuencia completa de operaciones")
    void testSecuenciaCompletaOperaciones() {
      SeparateChainingHashTable<String> tabla = SeparateChainingHashTable.empty();

      // Insertar
      Arrays.asList("manzana", "banana", "cereza").forEach(tabla::insert);
      assertEquals(3, tabla.size());

      // Buscar
      assertEquals("manzana", tabla.search("manzana"));
      assertTrue(tabla.contains("banana"));

      // Eliminar
      tabla.delete("banana");
      assertEquals(2, tabla.size());
      assertFalse(tabla.contains("banana"));

      // Insertar más
      Arrays.asList("durazno", "fresa").forEach(tabla::insert);
      assertEquals(4, tabla.size());

      // Iterar
      long contador = 0;
      for (String fruta : tabla) {
        assertNotNull(fruta);
        contador++;
      }
      assertEquals(4, contador);

      // Clear
      tabla.clear();
      assertTrue(tabla.isEmpty());
    }

    @Test
    @DisplayName("Integración: stress test con muchas operaciones")
    void testStressTestOperaciones() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.empty();
      int numOperaciones = 1000;

      // Insertar
      IntStream.range(0, numOperaciones).forEach(tabla::insert);
      assertEquals(numOperaciones, tabla.size());

      // Eliminar mitad
      IntStream.range(0, numOperaciones / 2).forEach(tabla::delete);
      assertEquals(numOperaciones / 2, tabla.size());

      // Verificar elementos restantes
      IntStream.range(numOperaciones / 2, numOperaciones)
              .forEach(i -> assertTrue(tabla.contains(i)));

      // Reinsertar
      IntStream.range(0, numOperaciones / 2).forEach(tabla::insert);
      assertEquals(numOperaciones, tabla.size());
    }

    @Test
    @DisplayName("Integración: copia y modificación independiente")
    void testCopiaIndependiente() {
      SeparateChainingHashTable<String> original = SeparateChainingHashTable.empty();
      Arrays.asList("a", "b", "c").forEach(original::insert);

      SeparateChainingHashTable<String> copia = SeparateChainingHashTable.copyOf(original);

      // Modificar original
      original.insert("d");
      original.delete("a");

      // Verificar que copia no se afectó
      assertEquals(3, original.size());
      assertEquals(3, copia.size());
      assertFalse(original.contains("a"));
      assertTrue(copia.contains("a"));
      assertTrue(original.contains("d"));
      assertFalse(copia.contains("d"));
    }

    @Test
    @DisplayName("Integración: operaciones con colisiones masivas")
    void testColisionesMasivas() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(5, 20.0);

      // Crear muchas claves con colisiones
      List<ColisionableKey> claves = IntStream.range(0, 100)
              .mapToObj(i -> new ColisionableKey(i, i % 5))
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);

      assertEquals(100, tabla.size());

      // Verificar todas presentes
      claves.forEach(key -> assertTrue(tabla.contains(key)));

      // Eliminar algunas
      claves.stream().limit(50).forEach(tabla::delete);

      assertEquals(50, tabla.size());

      // Verificar estado correcto
      claves.stream().limit(50)
              .forEach(key -> assertFalse(tabla.contains(key)));
      claves.stream().skip(50)
              .forEach(key -> assertTrue(tabla.contains(key)));
    }


    @Test
    @DisplayName("Integración: rendimiento con tabla grande")
    void testRendimientoTablaGrande() {
      SeparateChainingHashTable<Integer> tabla = SeparateChainingHashTable.withCapacity(10000);

      // Insertar 10000 elementos
      IntStream.range(0, 10000).forEach(tabla::insert);

      assertEquals(10000, tabla.size());

      // Búsquedas aleatorias
      assertTrue(tabla.contains(4567));
      assertTrue(tabla.contains(123));
      assertTrue(tabla.contains(9999));
      assertFalse(tabla.contains(10000));

      // Eliminar 1000 elementos
      IntStream.range(0, 1000).forEach(i -> tabla.delete(i * 10));

      assertEquals(9000, tabla.size());

      // Verificar eliminaciones
      IntStream.range(0, 1000).forEach(i -> assertFalse(tabla.contains(i * 10)));
    }

    @Test
    @DisplayName("Integración: mezcla de cadenas cortas y largas")
    void testMezclaCadenasCortasYLargas() {
      SeparateChainingHashTable<ColisionableKey> tabla = new SeparateChainingHashTable<>(10, 15.0);

      // Crear distribución irregular: algunas cadenas largas, otras cortas
      List<ColisionableKey> claves = IntStream.range(0, 150)
              .mapToObj(i -> {
                // 50% en cadena 0, 30% en cadena 1, resto distribuido
                int hash = i < 75 ? 0 : (i < 120 ? 1 : i % 10);
                return new ColisionableKey(i, hash);
              })
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);

      assertEquals(150, tabla.size());

      // Buscar en cadenas largas
      claves.stream().limit(75).forEach(key -> assertTrue(tabla.contains(key)));

      // Buscar en cadenas medianas
      claves.stream().skip(75).limit(45).forEach(key -> assertTrue(tabla.contains(key)));

      // Buscar en cadenas cortas
      claves.stream().skip(120).forEach(key -> assertTrue(tabla.contains(key)));

      // Eliminar de cadena larga
      claves.stream().limit(40).forEach(tabla::delete);
      assertEquals(110, tabla.size());

      // Verificar estado
      claves.stream().limit(40).forEach(key -> assertFalse(tabla.contains(key)));
      claves.stream().skip(40).forEach(key -> assertTrue(tabla.contains(key)));
    }
  }

  // Clases auxiliares para pruebas

  /**
   * Clase auxiliar para probar colisiones
   */
  static class ColisionableKey {
    final int id;
    final int hashBase;

    ColisionableKey(int id, int hashBase) {
      this.id = id;
      this.hashBase = hashBase;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      ColisionableKey that = (ColisionableKey) o;
      return id == that.id && hashBase == that.hashBase;
    }

    @Override
    public int hashCode() {
      return hashBase; // Todas las instancias con mismo hashBase colisionan
    }

    @Override
    public String toString() {
      return "ColisionableKey{id=" + id + ", hashBase=" + hashBase + "}";
    }
  }

  /**
   * Clase auxiliar para probar actualizaciones
   */
  static class MutableKey {
    final int id;
    final String value;

    MutableKey(int id, String value) {
      this.id = id;
      this.value = value;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      MutableKey that = (MutableKey) o;
      return id == that.id;
    }

    @Override
    public int hashCode() {
      return Integer.hashCode(id);
    }

    @Override
    public String toString() {
      return "MutableKey{id=" + id + ", value='" + value + "'}";
    }
  }
}