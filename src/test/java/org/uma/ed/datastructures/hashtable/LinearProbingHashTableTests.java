package org.uma.ed.datastructures.hashtable;

import org.junit.jupiter.api.*;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Conjunto completo de pruebas unitarias para LinearProbingHashTable
 *
 * @author Tests generados para verificar la implementación de LinearProbingHashTable
 */
@DisplayName("LinearProbingHashTable Tests")
class LinearProbingHashTableTest {

  @Nested
  @DisplayName("Pruebas de Constructores y Métodos Factory")
  class ConstructoresYFactoryTests {

    @Test
    @DisplayName("Constructor por defecto crea tabla vacía")
    void testConstructorPorDefecto() {
      LinearProbingHashTable<String> tabla = new LinearProbingHashTable<>();

      assertNotNull(tabla);
      assertTrue(tabla.isEmpty());
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("Constructor con parámetros válidos crea tabla correctamente")
    void testConstructorConParametros() {
      LinearProbingHashTable<Integer> tabla = new LinearProbingHashTable<>(17, 0.75);

      assertNotNull(tabla);
      assertTrue(tabla.isEmpty());
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("Constructor lanza excepción con numCells inválido")
    void testConstructorConNumCellsInvalido() {
      assertThrows(IllegalArgumentException.class, () -> {
        new LinearProbingHashTable<String>(0, 0.5);
      });

      assertThrows(IllegalArgumentException.class, () -> {
        new LinearProbingHashTable<String>(-5, 0.5);
      });
    }

    @Test
    @DisplayName("empty() crea tabla vacía")
    void testEmpty() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

      assertNotNull(tabla);
      assertTrue(tabla.isEmpty());
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("withCapacity() crea tabla con capacidad especificada")
    void testWithCapacity() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.withCapacity(100);

      assertNotNull(tabla);
      assertTrue(tabla.isEmpty());

      // Insertar 100 elementos no debería causar rehashing
      IntStream.range(0, 100).forEach(tabla::insert);
      assertEquals(100, tabla.size());
    }

    @Test
    @DisplayName("withCapacity() lanza excepción con capacidad inválida")
    void testWithCapacityInvalido() {
      assertThrows(IllegalArgumentException.class, () -> {
        LinearProbingHashTable.withCapacity(0);
      });

      assertThrows(IllegalArgumentException.class, () -> {
        LinearProbingHashTable.withCapacity(-10);
      });
    }

    @Test
    @DisplayName("copyOf() de LinearProbingHashTable crea copia exacta")
    void testCopyOfLinearProbing() {
      LinearProbingHashTable<String> original = LinearProbingHashTable.empty();
      Arrays.asList("uno", "dos", "tres").forEach(original::insert);

      LinearProbingHashTable<String> copia = LinearProbingHashTable.copyOf(original);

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
      HashTable<Integer> original = LinearProbingHashTable.empty();
      Arrays.asList(1, 2, 3).forEach(original::insert);

      LinearProbingHashTable<Integer> copia = LinearProbingHashTable.copyOf(original);

      assertEquals(original.size(), copia.size());
      assertTrue(copia.contains(1));
      assertTrue(copia.contains(2));
      assertTrue(copia.contains(3));
    }
  }

  @Nested
  @DisplayName("Pruebas de isEmpty() y size()")
  class IsEmptyYSizeTests {

    @Test
    @DisplayName("isEmpty() retorna true para tabla vacía")
    void testIsEmptyEnTablaVacia() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      assertTrue(tabla.isEmpty());
    }

    @Test
    @DisplayName("isEmpty() retorna false para tabla no vacía")
    void testIsEmptyEnTablaNoVacia() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      tabla.insert("elemento");
      assertFalse(tabla.isEmpty());
    }

    @Test
    @DisplayName("size() retorna 0 para tabla vacía")
    void testSizeEnTablaVacia() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("size() se incrementa correctamente con inserciones")
    void testSizeConInserciones() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();

      IntStream.range(1, 4).forEach(i -> {
        tabla.insert(i);
        assertEquals(i, tabla.size());
      });
    }

    @Test
    @DisplayName("size() no cambia al insertar duplicados")
    void testSizeConDuplicados() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

      tabla.insert("hola");
      assertEquals(1, tabla.size());

      tabla.insert("hola"); // duplicado
      assertEquals(1, tabla.size());
    }

    @Test
    @DisplayName("size() se decrementa con delete()")
    void testSizeConDelete() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();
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
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      tabla.insert("a");
      tabla.insert("b");
      tabla.insert("c");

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
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

      tabla.insert("primero");

      assertEquals(1, tabla.size());
      assertTrue(tabla.contains("primero"));
    }

    @Test
    @DisplayName("insert() añade múltiples elementos diferentes")
    void testInsertMultiplesElementos() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();

      IntStream.range(0, 10).forEach(tabla::insert);

      assertEquals(10, tabla.size());
      IntStream.range(0, 10).forEach(i -> assertTrue(tabla.contains(i)));
    }

    @Test
    @DisplayName("insert() reemplaza elemento duplicado sin aumentar size")
    void testInsertDuplicado() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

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
      LinearProbingHashTable<Integer> tabla = new LinearProbingHashTable<>(7, 0.5);

      // Insertar elementos para forzar rehashing
      IntStream.range(0, 20).forEach(tabla::insert);

      assertEquals(20, tabla.size());
      // Verificar que todos los elementos están presentes
      IntStream.range(0, 20).forEach(i -> assertTrue(tabla.contains(i)));
    }

    @Test
    @DisplayName("insert() maneja colisiones correctamente")
    void testInsertConColisiones() {
      LinearProbingHashTable<ColisionableKey> tabla = LinearProbingHashTable.empty();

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
    @DisplayName("insert() funciona con null como clave si se permite")
    void testInsertNull() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

      // Esto debería lanzar NullPointerException al calcular hashCode
      assertThrows(NullPointerException.class, () -> {
        tabla.insert(null);
      });
    }
  }

  @Nested
  @DisplayName("Pruebas de search()")
  class SearchTests {

    @Test
    @DisplayName("search() retorna null en tabla vacía")
    void testSearchEnTablaVacia() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      assertNull(tabla.search("noExiste"));
    }

    @Test
    @DisplayName("search() encuentra elemento existente")
    void testSearchElementoExistente() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      tabla.insert("encontrame");

      String resultado = tabla.search("encontrame");
      assertEquals("encontrame", resultado);
    }

    @Test
    @DisplayName("search() retorna null para elemento no existente")
    void testSearchElementoNoExistente() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();
      Arrays.asList(1, 2, 3).forEach(tabla::insert);

      assertNull(tabla.search(4));
      assertNull(tabla.search(100));
    }

    @Test
    @DisplayName("search() encuentra elementos después de colisiones")
    void testSearchConColisiones() {
      LinearProbingHashTable<ColisionableKey> tabla = LinearProbingHashTable.empty();

      ColisionableKey key1 = new ColisionableKey(1, 0);
      ColisionableKey key2 = new ColisionableKey(2, 0);
      ColisionableKey key3 = new ColisionableKey(3, 0);

      tabla.insert(key1);
      tabla.insert(key2);
      tabla.insert(key3);

      assertEquals(key1, tabla.search(key1));
      assertEquals(key2, tabla.search(key2));
      assertEquals(key3, tabla.search(key3));
    }

    @Test
    @DisplayName("search() encuentra elementos después de rehashing")
    void testSearchDespuesDeRehashing() {
      LinearProbingHashTable<Integer> tabla = new LinearProbingHashTable<>(7, 0.5);

      // Insertar suficientes elementos para forzar rehashing
      IntStream.range(0, 20).forEach(tabla::insert);

      // Verificar que todos se pueden encontrar
      IntStream.range(0, 20).forEach(i -> assertEquals(i, tabla.search(i)));
    }
  }

  @Nested
  @DisplayName("Pruebas de contains()")
  class ContainsTests {

    @Test
    @DisplayName("contains() retorna false en tabla vacía")
    void testContainsEnTablaVacia() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      assertFalse(tabla.contains("cualquiera"));
    }

    @Test
    @DisplayName("contains() retorna true para elemento existente")
    void testContainsElementoExistente() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      tabla.insert("estoy");

      assertTrue(tabla.contains("estoy"));
    }

    @Test
    @DisplayName("contains() retorna false para elemento no existente")
    void testContainsElementoNoExistente() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();
      Arrays.asList(1, 2).forEach(tabla::insert);

      assertFalse(tabla.contains(3));
      assertFalse(tabla.contains(100));
    }

    @Test
    @DisplayName("contains() funciona correctamente con múltiples elementos")
    void testContainsMultiplesElementos() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      List<String> elementos = Arrays.asList("a", "b", "c", "d", "e");

      elementos.forEach(tabla::insert);

      elementos.forEach(elem -> assertTrue(tabla.contains(elem)));

      assertFalse(tabla.contains("f"));
      assertFalse(tabla.contains("z"));
    }
  }

  @Nested
  @DisplayName("Pruebas de delete()")
  class DeleteTests {

    @Test
    @DisplayName("delete() en tabla vacía no causa error")
    void testDeleteEnTablaVacia() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

      assertDoesNotThrow(() -> tabla.delete("noExiste"));
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("delete() elimina elemento existente")
    void testDeleteElementoExistente() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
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
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();
      tabla.insert(1);
      tabla.insert(2);

      tabla.delete(3); // no existe

      assertEquals(2, tabla.size());
      assertTrue(tabla.contains(1));
      assertTrue(tabla.contains(2));
    }

    @Test
    @DisplayName("delete() múltiples elementos")
    void testDeleteMultiplesElementos() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();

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
    @DisplayName("delete() con relocación de cluster funciona correctamente")
    void testDeleteConRelocacionDeCluster() {
      LinearProbingHashTable<ColisionableKey> tabla = new LinearProbingHashTable<>(7, 0.9);

      // Crear un cluster de elementos con colisiones
      ColisionableKey key1 = new ColisionableKey(1, 0);
      ColisionableKey key2 = new ColisionableKey(2, 0);
      ColisionableKey key3 = new ColisionableKey(3, 0);

      tabla.insert(key1);
      tabla.insert(key2);
      tabla.insert(key3);

      // Eliminar elemento del medio del cluster
      tabla.delete(key2);

      assertEquals(2, tabla.size());
      assertTrue(tabla.contains(key1));
      assertFalse(tabla.contains(key2));
      assertTrue(tabla.contains(key3));
    }

    @Test
    @DisplayName("delete() y reinserción funciona correctamente")
    void testDeleteYReinsercion() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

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
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

      assertDoesNotThrow(() -> tabla.clear());
      assertTrue(tabla.isEmpty());
      assertEquals(0, tabla.size());
    }

    @Test
    @DisplayName("clear() elimina todos los elementos")
    void testClearEliminaTodos() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();

      IntStream.range(0, 50).forEach(tabla::insert);

      assertEquals(50, tabla.size());

      tabla.clear();

      assertEquals(0, tabla.size());
      assertTrue(tabla.isEmpty());

      IntStream.range(0, 50).forEach(i -> assertFalse(tabla.contains(i)));
    }

    @Test
    @DisplayName("clear() permite reinsertar elementos")
    void testClearYReinsercion() {
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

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
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      Iterator<String> it = tabla.iterator();

      assertFalse(it.hasNext());
    }

    @Test
    @DisplayName("iterator() recorre todos los elementos")
    void testIteratorRecorreTodos() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();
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
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();
      tabla.insert("unico");

      Iterator<String> it = tabla.iterator();
      assertTrue(it.hasNext());
      assertEquals("unico", it.next());
      assertFalse(it.hasNext());

      assertThrows(NoSuchElementException.class, () -> it.next());
    }

    @Test
    @DisplayName("múltiples iteradores pueden coexistir")
    void testMultiplesIteradores() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();
      Arrays.asList(1, 2, 3).forEach(tabla::insert);

      Iterator<Integer> it1 = tabla.iterator();
      Iterator<Integer> it2 = tabla.iterator();

      assertTrue(it1.hasNext());
      assertTrue(it2.hasNext());

      it1.next();
      assertTrue(it2.hasNext()); // it2 no se ve afectado
    }

    @Test
    @DisplayName("iterator() funciona con tabla grande")
    void testIteratorTablaGrande() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();
      int numElementos = 100;

      for (int i = 0; i < numElementos; i++) {
        tabla.insert(i);
      }

      int contador = 0;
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
      LinearProbingHashTable<Integer> tabla = new LinearProbingHashTable<>(7, 0.9);

      // Insertar muchos elementos
      IntStream.range(0, 100).forEach(tabla::insert);

      assertEquals(100, tabla.size());

      // Verificar que todos se pueden buscar
      IntStream.range(0, 100).forEach(i -> assertTrue(tabla.contains(i)));
    }

    @Test
    @DisplayName("tabla maneja elementos con mismo hashCode")
    void testElementosMismoHashCode() {
      LinearProbingHashTable<ColisionableKey> tabla = LinearProbingHashTable.empty();

      // Todas estas claves tienen el mismo hashCode
      IntStream.range(0, 10)
              .mapToObj(i -> new ColisionableKey(i, 42))
              .forEach(tabla::insert);

      assertEquals(10, tabla.size());
    }

    @Test
    @DisplayName("operaciones después de múltiples rehashings")
    void testMultiplesRehashings() {
      LinearProbingHashTable<Integer> tabla = new LinearProbingHashTable<>(5, 0.5);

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
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

      List<String> elementos = Arrays.asList("a", "b", "c", "d", "e");
      elementos.forEach(tabla::insert);

      assertEquals(5, tabla.size());

      elementos.forEach(tabla::delete);

      assertEquals(0, tabla.size());
      assertTrue(tabla.isEmpty());
    }

    @Test
    @DisplayName("toString() no lanza excepción")
    void testToString() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();

      assertDoesNotThrow(() -> {
        String str = tabla.toString();
        assertNotNull(str);
      });

      tabla.insert(1);
      tabla.insert(2);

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
      LinearProbingHashTable<String> tabla = LinearProbingHashTable.empty();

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
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.empty();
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
      LinearProbingHashTable<String> original = LinearProbingHashTable.empty();
      Arrays.asList("a", "b", "c").forEach(original::insert);

      LinearProbingHashTable<String> copia = LinearProbingHashTable.copyOf(original);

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
      LinearProbingHashTable<ColisionableKey> tabla = new LinearProbingHashTable<>(17, 0.9);

      // Crear muchas claves con colisiones
      List<ColisionableKey> claves = IntStream.range(0, 50)
              .mapToObj(i -> new ColisionableKey(i, i % 5))
              .collect(Collectors.toList());

      claves.forEach(tabla::insert);

      assertEquals(50, tabla.size());

      // Verificar todas presentes
      claves.forEach(key -> assertTrue(tabla.contains(key)));

      // Eliminar algunas
      claves.stream().limit(25).forEach(tabla::delete);

      assertEquals(25, tabla.size());

      // Verificar estado correcto
      claves.stream().limit(25)
              .forEach(key -> assertFalse(tabla.contains(key)));
      claves.stream().skip(25)
              .forEach(key -> assertTrue(tabla.contains(key)));
    }


    @Test
    @DisplayName("Integración: rendimiento con tabla grande")
    void testRendimientoTablaGrande() {
      LinearProbingHashTable<Integer> tabla = LinearProbingHashTable.withCapacity(10000);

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