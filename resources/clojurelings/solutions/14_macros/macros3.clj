(ns clojurelings.macros3
  (:require [clojure.test :refer [deftest is]]))

(defn- infix->prefix [form]
  (if (and (seq? form) (= 3 (count form)))
    (let [[lhs op rhs] form]
      (list op (infix->prefix lhs) (infix->prefix rhs)))
    form))

(defmacro infix [expr]
  (infix->prefix expr))

(deftest code-as-data-macro-test
  (is (= 3 (infix (1 + 2))))
  (is (= 21 (infix ((1 + 2) * (3 + 4)))))
  (is (= '(+ 1 2) (macroexpand-1 '(infix (1 + 2))))))
