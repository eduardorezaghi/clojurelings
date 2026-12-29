(ns clojurelings.quiz4
  (:require [clojure.test :refer [deftest is]]))

(def base-env
  {'+ + '- - '* * '/ / '= = '< < '> > 'inc inc 'dec dec})

(defn eval-expr [expr env]
  (cond
    (symbol? expr)
    (if (contains? env expr)
      (get env expr)
      (throw (ex-info (str "Unbound symbol: " expr) {:symbol expr})))

    (seq? expr)
    (let [[op & args] expr]
      (case op
        if
        (let [[test then else] args]
          (if (eval-expr test env)
            (eval-expr then env)
            (eval-expr else env)))

        let
        (let [[bindings body] args
              env' (reduce (fn [e [k v]]
                             (assoc e k (eval-expr v e)))
                           env
                           (partition 2 bindings))]
          (eval-expr body env'))

        fn
        (let [[params body] args]
          (fn [& call-args]
            (eval-expr body (merge env (zipmap params call-args)))))

        (let [f (eval-expr op env)
              evaluated-args (map #(eval-expr % env) args)]
          (apply f evaluated-args))))

    :else expr))

(deftest mini-lisp-evaluator-test
  (is (= 42 (eval-expr 42 base-env)))
  (is (= 7 (eval-expr '(+ 3 (* 2 2)) base-env)))
  (is (= :yes (eval-expr '(if (< 1 2) :yes :no) base-env)))
  (is (= :no  (eval-expr '(if (> 1 2) :yes :no) base-env)))
  (is (= 14 (eval-expr '(let [x 4 y (+ x 3)] (* y 2)) base-env)))
  (is (= 25 (eval-expr '((fn [x] (* x x)) 5) base-env)))
  (is (= 15 (eval-expr '(let [make-adder (fn [n] (fn [x] (+ x n)))
                              add-10 (make-adder 10)]
                          (add-10 5))
                       base-env)))
  (is (thrown? clojure.lang.ExceptionInfo
               (eval-expr 'unbound-sym base-env))))
