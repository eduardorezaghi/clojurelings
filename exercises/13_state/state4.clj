(ns clojurelings.state4
  (:require [clojure.test :refer [deftest is]]))

;; Clojure ships with crisp concurrency building blocks:
;; - `future`: evaluates a body on a background thread (`@f` blocks for the result)
;; - `promise`: write-once coordination cell (`deliver` + `@p`)
;; - `delay`: computes a value lazily ONCE on first `@d`
;; - `agent`: asynchronous, uncoordinated state (`send` + `await`)

;; TODO: Run `(f x)` and `(g y)` concurrently with `future` and return `[res1 res2]`.
(defn run-in-parallel [f x g y]
  ___)

;; TODO: Create a `delay` that increments `counter` and returns `:computed`.
(defn make-lazy-once [counter]
  ___)

;; TODO: Create an `agent` initialized to `[]`, send `(conj x)` for each `x` in
;; `items`, wait for all actions with `await`, and return `@ag`.
(defn collect-via-agent [items]
  ___)

;; Don't change the tests below!
(deftest concurrency-primitives-test
  (is (= [20 15] (run-in-parallel #(* 2 %) 10 #(+ 10 %) 5)))
  (let [p (promise)]
    (future (deliver p :ready))
    (is (= :ready @p)))
  (let [c (atom 0)
        d (make-lazy-once c)]
    (is (= 0 @c))
    (is (= :computed @d))
    (is (= :computed @d))
    (is (= 1 @c)))
  (is (= [1 2 3] (collect-via-agent [1 2 3]))))
