(ns clojurelings.quiz4
  (:require [clojure.test :refer [deftest is]]))

;; Final Capstone (inspired by SICP & clojure-runnable-playground Part 5!):
;; Build a tiny Lisp evaluator `(eval-expr expr env)` in ~25 lines of Clojure!
;;
;; Supported forms:
;; - Numbers, booleans, strings, keywords, nil -> evaluate to themselves
;; - Symbols -> look up in `env` (throw `ex-info` if unbound)
;; - `(if test then else)` -> evaluate `test`; if truthy eval `then`, else `else`
;; - `(let [k1 v1 k2 v2 ...] body)` -> evaluate bindings sequentially into `env`, then eval `body`
;; - `(fn [p1 p2 ...] body)` -> return a Clojure function (closure!) capturing `env`
;; - `(f arg1 arg2 ...)` -> evaluate `f` and each arg, then `(apply f-val arg-vals)`

(def base-env
  {'+ + '- - '* * '/ / '= = '< < '> > 'inc inc 'dec dec})

;; TODO: Implement `eval-expr`!
(defn eval-expr [expr env]
  ___)

;; Don't change the tests below!
(deftest mini-lisp-evaluator-test
  (is (= 42 (eval-expr 42 base-env)))
  (is (= 7 (eval-expr '(+ 3 (* 2 2)) base-env)))
  (is (= :yes (eval-expr '(if (< 1 2) :yes :no) base-env)))
  (is (= :no  (eval-expr '(if (> 1 2) :yes :no) base-env)))
  (is (= 14 (eval-expr '(let [x 4 y (+ x 3)] (* y 2)) base-env)))
  (is (= 25 (eval-expr '((fn [x] (* x x)) 5) base-env)))
  ;; Lexical closures!
  (is (= 15 (eval-expr '(let [make-adder (fn [n] (fn [x] (+ x n)))
                              add-10 (make-adder 10)]
                          (add-10 5))
                       base-env)))
  (is (thrown? clojure.lang.ExceptionInfo
               (eval-expr 'unbound-sym base-env))))
