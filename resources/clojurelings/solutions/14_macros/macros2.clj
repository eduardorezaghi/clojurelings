(ns clojurelings.macros2
  (:require [clojure.test :refer [deftest is]]))

(defmacro with-result-logged [log-atom & body]
  `(let [res# (do ~@body)]
     (swap! ~log-atom conj res#)
     res#))

(deftest splicing-and-gensym-test
  (let [log (atom [])
        evals (atom 0)
        res 999]
    (is (= 42 (with-result-logged log
                (swap! evals inc)
                (+ 40 2))))
    (is (= [42] @log))
    (is (= 1 @evals))
    (is (= 999 res))))
