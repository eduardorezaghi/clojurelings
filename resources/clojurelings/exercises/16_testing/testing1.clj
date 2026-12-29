(ns clojurelings.testing1
  (:require [clojure.test :refer [are deftest is testing]]))

;; Writing great tests is a first-class Clojure habit.
;; `clojure.test` gives you `deftest`, `testing`, `is`, `are`, and `thrown?`.

(defn is-even? [n]
  (zero? (mod n 2)))

(defn divide [a b]
  (when (zero? b)
    (throw (ex-info "Cannot divide by zero" {:a a :b b})))
  (/ a b))

;; TODO: Write at least 5 passing assertions inside `my-first-tests`:
;; 1. Test `is-even?` with an even number and an odd number
;; 2. Test `divide` with valid inputs (e.g. `10` and `2`)
;; 3. Test that `(divide 10 0)` throws `clojure.lang.ExceptionInfo` using `thrown-with-msg?`
;; 4. Use `are` to check at least two more `is-even?` cases!
(deftest my-first-tests
  (testing "is-even?"
    (is ___))
  (testing "divide"
    (is ___)))
